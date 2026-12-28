package com.h4ny.kernelmanager.data.diagnostics

import android.os.SystemClock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RamDiagnosticSource(
    private val reader: KernelFileReader,
    private val rootSource: RootDiagnosticSource
) {
    private companion object {
        val VM_FIELDS = listOf(
            "swappiness",
            "vfs_cache_pressure",
            "dirty_ratio",
            "dirty_background_ratio",
            "dirty_bytes",
            "dirty_background_bytes",
            "min_free_kbytes",
            "extra_free_kbytes",
            "page-cluster"
        )

        val ZRAM_NAME = Regex("zram[0-9]+")
    }

    private fun <T> DiagnosticResult<T>.valueOrNull(): T? =
        when (this) {
            is DiagnosticResult.Available -> value
            is DiagnosticResult.Unavailable -> null
        }

    private fun parseSections(
        raw: String
    ): Map<String, String> {
        val sections = mutableMapOf<String, String>()
        var key: String? = null
        val content = StringBuilder()
        var complete = false

        for (line in raw.lineSequence()) {
            when {
                line == "@@COMPLETE" -> {
                    complete = true
                    break
                }

                line == "@@END" -> {
                    val current = key
                    if (current != null) {
                        val value = content.toString().trim()

                        if (value.isNotEmpty()) {
                            sections[current] = value
                        }
                    }

                    key = null
                    content.clear()
                }

                line.startsWith("@@") -> {
                    key = line.removePrefix("@@")
                    content.clear()
                }

                key != null -> {
                    content.append(line).append('\n')
                }
            }
        }

        return if (complete) sections else emptyMap()
    }

    private fun parseZram(
        sections: Map<String, String>
    ): List<ZramInformation>? {
        val names = sections.keys.asSequence()
            .filter { it.startsWith("ZRAM:") }
            .map { it.substringAfter(':').substringBefore(':') }
            .filter { ZRAM_NAME.matches(it) }
            .distinct()
            .sorted()
            .toList()

        if (names.isEmpty()) return null

        return names.map { name ->
            fun field(key: String): String? =
                sections["ZRAM:$name:$key"]

            ZramInformation(
                deviceName = name,
                diskSizeBytes = field("disksize")
                    ?.toLongOrNull()
                    ?.takeIf { it >= 0 },
                initialized = when (field("initstate")) {
                    "0" -> false
                    "1" -> true
                    else -> null
                },
                algorithms = field("comp_algorithm")
                    ?.let(RamDiagnosticParser::parseAlgorithms),
                statistics = field("mm_stat")
                    ?.let(RamDiagnosticParser::parseZramStatistics),
                maxCompressionStreams = field("max_comp_streams")
                    ?.toIntOrNull()
                    ?.takeIf { it >= 0 }
            )
        }
    }

    suspend fun snapshot(
        allowRoot: Boolean
    ): RamInformation = withContext(Dispatchers.IO) {

        val memory = reader.read(KernelNode.MEM_INFO)
            .valueOrNull()
            ?.let(RamDiagnosticParser::parseMeminfo)

        val sections = if (allowRoot) {
            rootSource.readRamDetails()
                .valueOrNull()
                ?.let(::parseSections)
                .orEmpty()
        } else {
            emptyMap()
        }

        val swaps = sections["SWAPS"]
            ?.let(RamDiagnosticParser::parseSwaps)
            ?: reader.read(KernelNode.SWAPS)
                .valueOrNull()
                ?.let(RamDiagnosticParser::parseSwaps)

        val parameters = VM_FIELDS.mapNotNull { name ->
            val value = sections["VM:$name"]
                ?.toLongOrNull()
                ?.takeIf { it >= 0 }

            value?.let { name to it }
        }.toMap()

        RamInformation(
            memory = memory,
            swapDevices = swaps,
            zram = parseZram(sections),
            vmParameters = parameters,
            pressure = sections["PRESSURE"]
                ?.let(RamDiagnosticParser::parsePressure),
            sampledAtElapsedMs = SystemClock.elapsedRealtime()
        )
    }
}
