package com.h4ny.kernelmanager.data.profiles

/**
 * Fixed paths, enumerated fields and audited values only.
 * No caller-supplied shell command or path can enter this interface.
 */
internal object CpuProfileShell {
    private val bootPattern = Regex(
        "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}"
    )

    private val guard = """
        [ "${'$'}(/system/bin/id -u)" = 0 ] || exit 20
        [ "${'$'}(/system/bin/getprop ro.product.device)" = onclite ] || exit 20
        [ "${'$'}(/system/bin/uname -r)" = '$PROFILE_KERNEL' ] || exit 20
        [ "${'$'}(/system/bin/getenforce)" = Enforcing ] || exit 20
        base=/sys/devices/system/cpu/cpufreq
        set -- "${'$'}base"/policy*
        [ "${'$'}#" = 2 ] || exit 20
        [ -d "${'$'}base/policy0" ] && [ -d "${'$'}base/policy4" ] || exit 20
    """.trimIndent()

    val readCommand: String = guard + "\n" + """
        boot=${'$'}(/system/bin/cat /proc/sys/kernel/random/boot_id) || exit 20
        printf 'BOOT|%s\n' "${'$'}boot"
        for id in 0 4; do
            p="${'$'}base/policy${'$'}id"
            cores=${'$'}(/system/bin/cat "${'$'}p/related_cpus") || exit 20
            driver=${'$'}(/system/bin/cat "${'$'}p/scaling_driver") || exit 20
            freqs=${'$'}(/system/bin/cat "${'$'}p/scaling_available_frequencies") || exit 20
            govs=${'$'}(/system/bin/cat "${'$'}p/scaling_available_governors") || exit 20
            hmin=${'$'}(/system/bin/cat "${'$'}p/cpuinfo_min_freq") || exit 20
            hmax=${'$'}(/system/bin/cat "${'$'}p/cpuinfo_max_freq") || exit 20
            min=${'$'}(/system/bin/cat "${'$'}p/scaling_min_freq") || exit 20
            max=${'$'}(/system/bin/cat "${'$'}p/scaling_max_freq") || exit 20
            gov=${'$'}(/system/bin/cat "${'$'}p/scaling_governor") || exit 20
            printf '%s|%s|%s|%s|%s|%s|%s|%s|%s|%s\n' "${'$'}id" "${'$'}cores" "${'$'}driver" "${'$'}freqs" "${'$'}govs" "${'$'}hmin" "${'$'}hmax" "${'$'}min" "${'$'}max" "${'$'}gov"
        done
        printf 'END\n'
    """.trimIndent()

    fun writeCommand(
        bootId: String,
        policy: CpuPolicyId,
        expected: CpuSettings,
        field: CpuSettingField,
        value: String
    ): String? {
        if (!bootPattern.matches(bootId)) return null
        if (!valid(policy, expected)) return null
        val next = when (field) {
            CpuSettingField.MIN -> expected.copy(minKhz = value.toIntOrNull() ?: return null)
            CpuSettingField.MAX -> expected.copy(maxKhz = value.toIntOrNull() ?: return null)
            CpuSettingField.GOVERNOR -> expected.copy(governor = value)
        }
        if (!valid(policy, next)) return null
        val canonicalValue = when (field) {
            CpuSettingField.MIN -> next.minKhz.toString()
            CpuSettingField.MAX -> next.maxKhz.toString()
            CpuSettingField.GOVERNOR -> next.governor
        }
        if (canonicalValue != value) return null

        val cores = policy.cores.joinToString(" ")
        return guard + "\n" + """
            [ "${'$'}(/system/bin/cat /proc/sys/kernel/random/boot_id)" = '$bootId' ] || exit 20
            p="${'$'}base/policy${policy.number}"
            [ "${'$'}(/system/bin/cat "${'$'}p/related_cpus")" = '$cores' ] || exit 20
            [ "${'$'}(/system/bin/cat "${'$'}p/scaling_driver")" = msm ] || exit 20
            [ "${'$'}(/system/bin/cat "${'$'}p/cpuinfo_min_freq")" = '${policy.frequencies.minOrNull()}' ] || exit 20
            [ "${'$'}(/system/bin/cat "${'$'}p/cpuinfo_max_freq")" = '${policy.frequencies.maxOrNull()}' ] || exit 20
            freqs=" ${'$'}(/system/bin/cat "${'$'}p/scaling_available_frequencies") " || exit 20
            govs=" ${'$'}(/system/bin/cat "${'$'}p/scaling_available_governors") " || exit 20
            case "${'$'}freqs" in *' ${next.minKhz} '*) ;; *) exit 20 ;; esac
            case "${'$'}freqs" in *' ${next.maxKhz} '*) ;; *) exit 20 ;; esac
            case "${'$'}govs" in *' ${next.governor} '*) ;; *) exit 20 ;; esac
            [ "${'$'}(/system/bin/cat "${'$'}p/scaling_min_freq")" = '${expected.minKhz}' ] || exit 20
            [ "${'$'}(/system/bin/cat "${'$'}p/scaling_max_freq")" = '${expected.maxKhz}' ] || exit 20
            [ "${'$'}(/system/bin/cat "${'$'}p/scaling_governor")" = '${expected.governor}' ] || exit 20
            [ -w "${'$'}p/${field.fileName}" ] || exit 20
            printf '%s\n' '$canonicalValue' > "${'$'}p/${field.fileName}" || exit 21
            [ "${'$'}(/system/bin/cat "${'$'}p/${field.fileName}")" = '$canonicalValue' ] || exit 21
            printf 'VERIFIED\n'
        """.trimIndent()
    }

    private fun valid(id: CpuPolicyId, settings: CpuSettings): Boolean =
        settings.minKhz in id.frequencies && settings.maxKhz in id.frequencies &&
            settings.minKhz <= settings.maxKhz && settings.governor in knownGovernors

    fun parse(output: String): CpuProfileSnapshot? {
        val lines = output.trim().lines()
        if (lines.size != 4 || lines.last() != "END") return null
        val boot = lines.first().removePrefix("BOOT|")
        if (!bootPattern.matches(boot) || lines.first() != "BOOT|$boot") return null
        val policies = mutableMapOf<CpuPolicyId, CpuPolicyState>()
        for (line in lines.subList(1, 3)) {
            val p = line.split('|')
            if (p.size != 10) return null
            val id = CpuPolicyId.entries.singleOrNull { it.number.toString() == p[0] }
                ?: return null
            if (id in policies) return null
            val related = ints(p[1]) ?: return null
            val frequencies = ints(p[3]) ?: return null
            if (frequencies.size != frequencies.toSet().size) return null
            val governors = p[4].trim().split(Regex("\\s+")).toSet()
            policies[id] = CpuPolicyState(
                id, related, p[2], frequencies.toSet(), governors,
                p[5].toIntOrNull() ?: return null,
                p[6].toIntOrNull() ?: return null,
                CpuSettings(p[7].toIntOrNull() ?: return null,
                    p[8].toIntOrNull() ?: return null, p[9])
            )
        }
        return CpuProfileSnapshot(boot, policies.toMap()).takeIf { it.isReference() }
    }

    private fun ints(value: String): List<Int>? {
        val result = mutableListOf<Int>()
        for (part in value.trim().split(Regex("\\s+"))) {
            result += part.toIntOrNull() ?: return null
        }
        return result
    }
}
