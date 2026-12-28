package com.h4ny.kernelmanager.data.diagnostics

data class RamMemoryDetails(
    val totalBytes: Long?,
    val availableBytes: Long?,
    val freeBytes: Long?,
    val cachedBytes: Long?,
    val buffersBytes: Long?,
    val anonymousBytes: Long?,
    val sharedBytes: Long?,
    val slabBytes: Long?,
    val reclaimableBytes: Long?,
    val unreclaimableBytes: Long?,
    val swapCachedBytes: Long?,
    val kernelStackBytes: Long?,
    val pageTablesBytes: Long?,
    val swapTotalBytes: Long?,
    val swapFreeBytes: Long?
) {
    val usedBytes: Long?
        get() = validDifference(totalBytes, availableBytes)

    val usagePercent: Double?
        get() = validPercentage(usedBytes, totalBytes)

    val swapUsedBytes: Long?
        get() = validDifference(swapTotalBytes, swapFreeBytes)

    val swapUsagePercent: Double?
        get() = validPercentage(swapUsedBytes, swapTotalBytes)
}

data class RamSwapDevice(
    val path: String,
    val type: String,
    val totalBytes: Long,
    val usedBytes: Long,
    val priority: Int
) {
    val usagePercent: Double?
        get() = validPercentage(usedBytes, totalBytes)
}

data class ZramMemoryStatistics(
    val originalBytes: Long,
    val compressedBytes: Long,
    val memoryUsedBytes: Long,
    val memoryLimitBytes: Long? = null,
    val maximumMemoryUsedBytes: Long? = null,
    val samePages: Long? = null,
    val compactedPages: Long? = null,
    val hugePages: Long? = null
) {
    val compressionRatio: Double?
        get() = if (originalBytes > 0 && compressedBytes > 0) {
            originalBytes.toDouble() / compressedBytes
        } else {
            null
        }

    val memorySavingsBytes: Long
        get() = originalBytes - memoryUsedBytes

    val memorySavingsPercent: Double?
        get() = if (originalBytes > 0) {
            memorySavingsBytes.toDouble() /
                originalBytes * 100.0
        } else {
            null
        }
}

data class ZramAlgorithms(
    val active: String?,
    val available: List<String>
)

data class ZramInformation(
    val deviceName: String,
    val diskSizeBytes: Long?,
    val initialized: Boolean?,
    val algorithms: ZramAlgorithms?,
    val statistics: ZramMemoryStatistics?,
    val maxCompressionStreams: Int?
)

data class MemoryPressureSample(
    val average10: Double,
    val average60: Double,
    val average300: Double,
    val totalMicroseconds: Long
)

data class MemoryPressureInformation(
    val some: MemoryPressureSample?,
    val full: MemoryPressureSample?
)

data class RamInformation(
    val memory: RamMemoryDetails?,
    val swapDevices: List<RamSwapDevice>?,
    val zram: List<ZramInformation>?,
    val vmParameters: Map<String, Long>,
    val pressure: MemoryPressureInformation?,
    val sampledAtElapsedMs: Long
)

private fun validDifference(
    total: Long?,
    free: Long?
): Long? {
    if (total == null || free == null) return null
    if (total < 0 || free !in 0L..total) return null
    return total - free
}

private fun validPercentage(
    used: Long?,
    total: Long?
): Double? {
    if (used == null || total == null || total <= 0) {
        return null
    }

    if (used !in 0L..total) return null

    return used.toDouble() / total * 100.0
}

internal object RamDiagnosticParser {

    private val whitespace = Regex("\\s+")

    private fun kibToBytes(value: Long?): Long? {
        if (value == null || value < 0) return null
        if (value > Long.MAX_VALUE / 1024L) return null
        return value * 1024L
    }

    fun parseMeminfo(raw: String): RamMemoryDetails? {
        val fields = mutableMapOf<String, Long>()

        for (line in raw.lineSequence()) {
            val separator = line.indexOf(':')
            if (separator <= 0) continue

            val key = line.substring(0, separator)
            val parts = line.substring(separator + 1)
                .trim()
                .split(whitespace)

            if (parts.size != 2 || parts[1] != "kB") {
                continue
            }

            val bytes = kibToBytes(
                parts[0].toLongOrNull()
            ) ?: continue

            fields[key] = bytes
        }

        val total = fields["MemTotal"] ?: return null
        if (total <= 0) return null

        return RamMemoryDetails(
            totalBytes = total,
            availableBytes = fields["MemAvailable"],
            freeBytes = fields["MemFree"],
            cachedBytes = fields["Cached"],
            buffersBytes = fields["Buffers"],
            anonymousBytes = fields["AnonPages"],
            sharedBytes = fields["Shmem"],
            slabBytes = fields["Slab"],
            reclaimableBytes = fields["SReclaimable"],
            unreclaimableBytes = fields["SUnreclaim"],
            swapCachedBytes = fields["SwapCached"],
            kernelStackBytes = fields["KernelStack"],
            pageTablesBytes = fields["PageTables"],
            swapTotalBytes = fields["SwapTotal"],
            swapFreeBytes = fields["SwapFree"]
        )
    }

    fun parseSwaps(raw: String): List<RamSwapDevice>? {
        val lines = raw.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()

        if (lines.isEmpty()) return null

        val header = lines.first().split(whitespace)

        if (header != listOf(
                "Filename", "Type", "Size",
                "Used", "Priority"
            )
        ) {
            return null
        }

        val devices = mutableListOf<RamSwapDevice>()

        for (line in lines.drop(1)) {
            val fields = line.split(whitespace)
            if (fields.size != 5) return null

            val total = kibToBytes(
                fields[2].toLongOrNull()
            ) ?: return null

            val used = kibToBytes(
                fields[3].toLongOrNull()
            ) ?: return null

            val priority = fields[4].toIntOrNull()
                ?: return null

            if (used > total) return null

            devices += RamSwapDevice(
                path = fields[0],
                type = fields[1],
                totalBytes = total,
                usedBytes = used,
                priority = priority
            )
        }

        return devices
    }

    fun parseZramStatistics(
        raw: String
    ): ZramMemoryStatistics? {
        val fields = raw.trim().split(whitespace)

        if (fields.size < 3) return null

        val values = fields.take(3).map {
            it.toLongOrNull() ?: return null
        }

        if (values.any { it < 0 }) return null

        fun optionalCounter(index: Int): Long? =
            fields.getOrNull(index)
                ?.toLongOrNull()
                ?.takeIf { it >= 0 }

        return ZramMemoryStatistics(
            originalBytes = values[0],
            compressedBytes = values[1],
            memoryUsedBytes = values[2],
            memoryLimitBytes = optionalCounter(3),
            maximumMemoryUsedBytes = optionalCounter(4),
            samePages = optionalCounter(5),
            compactedPages = optionalCounter(6),
            hugePages = optionalCounter(7)
        )
    }

    fun parseAlgorithms(raw: String): ZramAlgorithms? {
        val tokens = raw.trim()
            .split(whitespace)
            .filter { it.isNotBlank() }

        if (tokens.isEmpty()) return null

        val active = tokens.filter {
            it.startsWith("[") && it.endsWith("]")
        }

        if (active.size > 1) return null

        val available = tokens.map {
            it.removePrefix("[").removeSuffix("]")
        }

        val validName = Regex("[A-Za-z0-9_-]+")

        if (available.any { !validName.matches(it) }) {
            return null
        }

        return ZramAlgorithms(
            active = active.singleOrNull()
                ?.removePrefix("[")
                ?.removeSuffix("]"),
            available = available.distinct()
        )
    }

    fun parsePressure(
        raw: String
    ): MemoryPressureInformation? {
        val samples =
            mutableMapOf<String, MemoryPressureSample>()

        for (line in raw.lineSequence()) {
            val fields = line.trim().split(whitespace)

            val type = fields.firstOrNull() ?: continue

            if (type != "some" && type != "full") {
                continue
            }

            val values = fields.drop(1)
                .mapNotNull { token ->
                    val pair = token.split("=", limit = 2)
                    if (pair.size == 2) {
                        pair[0] to pair[1]
                    } else {
                        null
                    }
                }
                .toMap()

            fun average(key: String): Double? {
                return values[key]?.toDoubleOrNull()
                    ?.takeIf {
                        it.isFinite() && it in 0.0..100.0
                    }
            }

            val avg10 = average("avg10") ?: continue
            val avg60 = average("avg60") ?: continue
            val avg300 = average("avg300") ?: continue

            val total = values["total"]
                ?.toLongOrNull()
                ?.takeIf { it >= 0 }
                ?: continue

            samples[type] = MemoryPressureSample(
                average10 = avg10,
                average60 = avg60,
                average300 = avg300,
                totalMicroseconds = total
            )
        }

        if (samples.isEmpty()) return null

        return MemoryPressureInformation(
            some = samples["some"],
            full = samples["full"]
        )
    }
}
