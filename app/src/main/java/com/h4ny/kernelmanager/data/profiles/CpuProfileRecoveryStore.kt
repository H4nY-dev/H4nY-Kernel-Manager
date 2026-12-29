package com.h4ny.kernelmanager.data.profiles

import android.content.Context
import android.util.AtomicFile
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal data class CpuProfileRecoveryRecord(
    val bootId: String,
    val settings: Map<CpuPolicyId, CpuSettings>,
    val pending: Boolean
)

internal interface CpuProfileRecoveryStore {
    suspend fun load(): CpuProfileRecoveryRecord?
    suspend fun save(record: CpuProfileRecoveryRecord?)
}

internal object CpuProfileRecoveryCodec {
    private val bootPattern = Regex("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}")

    fun encode(record: CpuProfileRecoveryRecord?): String {
        if (record == null) return "EMPTY\n"
        require(bootPattern.matches(record.bootId))
        require(record.settings.keys == CpuPolicyId.entries.toSet())
        return buildString {
            append("KM5|").append(record.bootId).append('|')
                .append(if (record.pending) "1" else "0").append('\n')
            for (id in CpuPolicyId.entries) {
                val s = record.settings.getValue(id)
                require(valid(id, s))
                append(id.number).append('|').append(s.minKhz).append('|')
                    .append(s.maxKhz).append('|').append(s.governor).append('\n')
            }
        }
    }

    fun decode(text: String): CpuProfileRecoveryRecord? {
        if (text == "EMPTY\n") return null
        require(text.length <= 512 && text.endsWith('\n'))
        val lines = text.dropLast(1).split('\n')
        require(lines.size == 3)
        val header = lines[0].split('|')
        require(header.size == 3 && header[0] == "KM5")
        require(bootPattern.matches(header[1]) && header[2] in setOf("0", "1"))
        val settings = CpuPolicyId.entries.mapIndexed { index, id ->
            val fields = lines[index + 1].split('|')
            require(fields.size == 4 && fields[0] == id.number.toString())
            val s = CpuSettings(fields[1].toInt(), fields[2].toInt(), fields[3])
            require(valid(id, s))
            id to s
        }.toMap()
        return CpuProfileRecoveryRecord(header[1], settings, header[2] == "1")
            .also { require(encode(it) == text) }
    }

    private fun valid(id: CpuPolicyId, s: CpuSettings): Boolean =
        s.minKhz in id.frequencies && s.maxKhz in id.frequencies &&
            s.minKhz <= s.maxKhz && s.governor in knownGovernors
}

/** The engine serializes access. No backup/restore across devices or boots. */
internal class FileCpuProfileRecoveryStore(context: Context) : CpuProfileRecoveryStore {
    private val base = File(context.noBackupFilesDir, "cpu-profile-recovery-v1")
    private val file = AtomicFile(base)

    private fun readRecord(): CpuProfileRecoveryRecord? {
        // A legacy backup or interrupted first write is not silently discarded.
        val backup = File(base.path + ".bak")
        val staging = File(base.path + ".new")
        if (!base.exists() && !backup.exists()) {
            check(!staging.exists()) { "Incomplete recovery file" }
            return null
        }
        val text = file.openRead().use {
            val bytes = ByteArray(513)
            var size = 0
            while (size < bytes.size) {
                val count = it.read(bytes, size, bytes.size - size)
                if (count < 0) break
                size += count
            }
            require(size <= 512)
            String(bytes, 0, size, Charsets.UTF_8)
        }
        return CpuProfileRecoveryCodec.decode(text)
    }

    override suspend fun load(): CpuProfileRecoveryRecord? =
        withContext(Dispatchers.IO) { readRecord() }

    override suspend fun save(record: CpuProfileRecoveryRecord?) {
        withContext(Dispatchers.IO) {
            val bytes = CpuProfileRecoveryCodec.encode(record).toByteArray(Charsets.UTF_8)
            val stream = file.startWrite()
            try {
                stream.write(bytes)
                file.finishWrite(stream)
            } catch (error: Exception) {
                file.failWrite(stream)
                throw error
            }
            check(readRecord() == record) { "Recovery write could not be verified" }
        }
    }
}

internal class InMemoryCpuProfileRecoveryStore : CpuProfileRecoveryStore {
    private var record: CpuProfileRecoveryRecord? = null
    override suspend fun load() = record
    override suspend fun save(record: CpuProfileRecoveryRecord?) { this.record = record }
}
