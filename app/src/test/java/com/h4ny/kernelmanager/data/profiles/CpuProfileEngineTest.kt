package com.h4ny.kernelmanager.data.profiles

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class CpuProfileEngineTest {
    private val boot = "01234567-89ab-cdef-0123-456789abcdef"

    private fun snapshot(profile: CpuProfile = CpuProfile.BALANCED): CpuProfileSnapshot =
        CpuProfileSnapshot(boot, CpuPolicyId.entries.associateWith { id ->
            CpuPolicyState(id, id.cores, "msm", id.frequencies, knownGovernors,
                id.frequencies.minOrNull()!!, id.frequencies.maxOrNull()!!,
                profile.settings.getValue(id))
        })

    private inner class FakeBackend : CpuProfileBackend {
        var live = snapshot()
        var writes = 0
        var unavailable = false
        var rejectAt: Int? = null
        var unknownAt: Int? = null
        var rejectFrom: Int? = null
        val order = mutableListOf<CpuSettingField>()

        override suspend fun read() = if (unavailable) null else live

        override suspend fun write(
            bootId: String, policy: CpuPolicyId, expected: CpuSettings,
            field: CpuSettingField, value: String
        ): CpuWriteResult {
            writes++
            order += field
            val current = live.policies.getValue(policy)
            if (bootId != live.bootId || current.settings != expected ||
                rejectAt == writes || (rejectFrom?.let { writes >= it } == true)
            ) return CpuWriteResult.REJECTED
            val next = when (field) {
                CpuSettingField.MIN -> expected.copy(minKhz = value.toInt())
                CpuSettingField.MAX -> expected.copy(maxKhz = value.toInt())
                CpuSettingField.GOVERNOR -> expected.copy(governor = value)
            }
            if (!current.supports(next)) return CpuWriteResult.REJECTED
            live = live.copy(policies = live.policies + (policy to current.copy(settings = next)))
            return if (unknownAt == writes) CpuWriteResult.UNKNOWN else CpuWriteResult.VERIFIED
        }
    }

    @Test fun allProfilesAndRestore() = runBlocking {
        val backend = FakeBackend()
        val engine = CpuProfileEngine(backend)
        assertEquals(CpuProfile.BALANCED, engine.inspect().snapshot?.matchingProfile)
        for (profile in listOf(CpuProfile.BATTERY, CpuProfile.PERFORMANCE, CpuProfile.BALANCED, CpuProfile.BATTERY)) {
            assertEquals(CpuProfileStatus.APPLIED, engine.apply(profile).status)
            assertEquals(profile, engine.inspect().snapshot?.matchingProfile)
        }
        assertEquals(CpuProfileStatus.RESTORED, engine.restoreOriginal().status)
        assertEquals(snapshot(), backend.live)
        assertFalse(engine.inspect().canRestore)
    }

    @Test fun noOpDoesNotWrite() = runBlocking {
        val backend = FakeBackend()
        val engine = CpuProfileEngine(backend)
        assertEquals(CpuProfileStatus.ALREADY_MATCHES, engine.apply(CpuProfile.BALANCED).status)
        assertEquals(0, backend.writes)
        assertEquals(CpuProfileStatus.NO_ORIGINAL, engine.restoreOriginal().status)
    }

    @Test fun failureOnSecondPolicyRestoresBoth() = runBlocking {
        val backend = FakeBackend().apply { rejectAt = 2 }
        val result = CpuProfileEngine(backend).apply(CpuProfile.BATTERY)
        assertEquals(CpuProfileStatus.ROLLED_BACK, result.status)
        assertEquals(snapshot(), backend.live)
    }

    @Test fun unknownWriteDoesNotClaimVerifiedRollback() = runBlocking {
        val backend = FakeBackend().apply { unknownAt = 1 }
        val engine = CpuProfileEngine(backend)
        assertEquals(CpuProfileStatus.ROLLBACK_UNCERTAIN, engine.apply(CpuProfile.BATTERY).status)
        assertTrue(engine.inspect().recoveryRequired)
        assertEquals(CpuProfileStatus.RECOVERY_REQUIRED, engine.apply(CpuProfile.PERFORMANCE).status)
        assertEquals(CpuProfileStatus.RESTORED, engine.restoreOriginal().status)
        assertFalse(engine.inspect().recoveryRequired)
    }

    @Test fun failedRollbackBlocksFurtherApplication() = runBlocking {
        val backend = FakeBackend().apply { rejectFrom = 2 }
        val engine = CpuProfileEngine(backend)
        assertEquals(CpuProfileStatus.ROLLBACK_UNCERTAIN, engine.apply(CpuProfile.BATTERY).status)
        assertEquals(CpuProfileStatus.RECOVERY_REQUIRED, engine.apply(CpuProfile.PERFORMANCE).status)
        backend.rejectFrom = null
        assertEquals(CpuProfileStatus.RESTORED, engine.restoreOriginal().status)
        assertEquals(snapshot(), backend.live)
    }

    @Test fun unsupportedReferenceNeverWrites() = runBlocking {
        val backend = FakeBackend()
        val id = CpuPolicyId.POLICY0
        val policy = backend.live.policies.getValue(id)
        backend.live = backend.live.copy(policies = backend.live.policies +
            (id to policy.copy(driver = "unknown")))
        val engine = CpuProfileEngine(backend)
        assertEquals(CpuProfileStatus.UNAVAILABLE, engine.apply(CpuProfile.BATTERY).status)
        assertEquals(0, backend.writes)
    }

    @Test fun bootChangeInvalidatesOriginal() = runBlocking {
        val backend = FakeBackend()
        val engine = CpuProfileEngine(backend)
        engine.apply(CpuProfile.BATTERY)
        backend.live = snapshot().copy(bootId = "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee")
        val count = backend.writes
        assertEquals(CpuProfileStatus.NO_ORIGINAL, engine.restoreOriginal().status)
        assertEquals(count, backend.writes)
    }

    @Test fun maxBeforeMinWhenRangesDoNotOverlap() = runBlocking {
        val backend = FakeBackend()
        val id = CpuPolicyId.POLICY0
        val policy = backend.live.policies.getValue(id)
        backend.live = backend.live.copy(policies = backend.live.policies +
            (id to policy.copy(settings = CpuSettings(614400, 883200, "schedutil"))))
        assertEquals(CpuProfileStatus.APPLIED, CpuProfileEngine(backend).apply(CpuProfile.PERFORMANCE).status)
        assertEquals(listOf(CpuSettingField.MAX, CpuSettingField.MIN), backend.order.take(2))
    }

    @Test fun parserRejectsMissingAndDuplicatePolicies() {
        val lines = listOf(
            "BOOT|$boot",
            "0|0 1 2 3|msm|614400 883200 1036800 1363200 1536000 1670400 1804800|schedutil|614400|1804800|614400|1804800|schedutil",
            "4|4 5 6 7|msm|633600 902400 1094400 1401600 1555200 1804800|schedutil|633600|1804800|633600|1804800|schedutil",
            "END"
        )
        assertEquals(CpuProfile.BALANCED, CpuProfileShell.parse(lines.joinToString("\n"))?.matchingProfile)
        assertNull(CpuProfileShell.parse(lines.dropLast(1).joinToString("\n")))
        assertNull(CpuProfileShell.parse(listOf(lines[0], lines[1], lines[1], lines[3]).joinToString("\n")))
    }

    @Test fun shellRejectsUnexpectedValues() {
        val id = CpuPolicyId.POLICY0
        val settings = CpuProfile.BALANCED.settings.getValue(id)
        assertNull(CpuProfileShell.writeCommand(boot, id, settings, CpuSettingField.MAX, "9999999"))
        assertNull(CpuProfileShell.writeCommand(boot, id, settings, CpuSettingField.GOVERNOR, "schedutil; echo bad"))
        assertNull(CpuProfileShell.writeCommand("not-a-boot-id", id, settings, CpuSettingField.MIN, "614400"))
        assertNotNull(CpuProfileShell.writeCommand(boot, id, settings, CpuSettingField.MAX, "1363200"))
    }

    private class FaultStore : CpuProfileRecoveryStore {
        var record: CpuProfileRecoveryRecord? = null
        var saves = 0
        var failSaveAt: Int? = null
        var failLoad = false

        override suspend fun load(): CpuProfileRecoveryRecord? {
            check(!failLoad)
            return record
        }

        override suspend fun save(record: CpuProfileRecoveryRecord?) {
            saves++
            check(saves != failSaveAt)
            this.record = record
        }
    }

    @Test fun originalSurvivesEngineRecreation() = runBlocking {
        val backend = FakeBackend()
        val store = FaultStore()
        assertEquals(CpuProfileStatus.APPLIED, CpuProfileEngine(backend, store).apply(CpuProfile.BATTERY).status)
        assertFalse(store.record!!.pending)
        val recreated = CpuProfileEngine(backend, store)
        assertTrue(recreated.inspect().canRestore)
        assertEquals(CpuProfileStatus.RESTORED, recreated.restoreOriginal().status)
        assertEquals(snapshot(), backend.live)
        assertNull(store.record)
    }

    @Test fun pendingRecordBlocksAfterProcessDeath() = runBlocking {
        val backend = FakeBackend().apply { live = snapshot(CpuProfile.BATTERY) }
        val store = FaultStore().apply {
            record = CpuProfileRecoveryRecord(boot, snapshot().settings, true)
        }
        val engine = CpuProfileEngine(backend, store)
        assertTrue(engine.inspect().recoveryRequired)
        assertTrue(engine.inspect().canRestore)
        assertEquals(CpuProfileStatus.RECOVERY_REQUIRED, engine.apply(CpuProfile.PERFORMANCE).status)
        assertEquals(0, backend.writes)
        assertEquals(CpuProfileStatus.RESTORED, engine.restoreOriginal().status)
        assertEquals(snapshot(), backend.live)
    }

    @Test fun failedInitialPersistencePreventsAllWrites() = runBlocking {
        val backend = FakeBackend()
        val store = FaultStore().apply { failSaveAt = 1 }
        assertEquals(CpuProfileStatus.STORAGE_ERROR, CpuProfileEngine(backend, store).apply(CpuProfile.BATTERY).status)
        assertEquals(0, backend.writes)
        assertNull(store.record)
    }

    @Test fun failedFinalPersistenceLeavesRecoveryPending() = runBlocking {
        val backend = FakeBackend()
        val store = FaultStore().apply { failSaveAt = 2 }
        assertEquals(CpuProfileStatus.STORAGE_ERROR, CpuProfileEngine(backend, store).apply(CpuProfile.BATTERY).status)
        assertTrue(store.record!!.pending)
        val recreated = CpuProfileEngine(backend, store)
        assertTrue(recreated.inspect().recoveryRequired)
        assertEquals(CpuProfileStatus.RESTORED, recreated.restoreOriginal().status)
        assertEquals(snapshot(), backend.live)
    }

    @Test fun corruptStorageBlocksControls() = runBlocking {
        val backend = FakeBackend()
        val store = FaultStore().apply { failLoad = true }
        val engine = CpuProfileEngine(backend, store)
        assertTrue(engine.inspect().storageError)
        assertFalse(engine.inspect().canRestore)
        assertEquals(CpuProfileStatus.STORAGE_ERROR, engine.apply(CpuProfile.BATTERY).status)
        assertEquals(0, backend.writes)
    }

    @Test fun stalePendingRecordNeverRestoredAfterReboot() = runBlocking {
        val backend = FakeBackend().apply {
            live = snapshot().copy(bootId = "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee")
        }
        val store = FaultStore().apply {
            record = CpuProfileRecoveryRecord(boot, snapshot(CpuProfile.BATTERY).settings, true)
        }
        val engine = CpuProfileEngine(backend, store)
        assertFalse(engine.inspect().recoveryRequired)
        assertNull(store.record)
        assertEquals(CpuProfileStatus.NO_ORIGINAL, engine.restoreOriginal().status)
        assertEquals(0, backend.writes)
    }

    @Test fun recoveryCodecChecksExactRecordAndRejectsTampering() {
        val record = CpuProfileRecoveryRecord(boot, snapshot().settings, true)
        val encoded = CpuProfileRecoveryCodec.encode(record)
        assertEquals(record, CpuProfileRecoveryCodec.decode(encoded))
        assertNull(CpuProfileRecoveryCodec.decode("EMPTY\n"))
        for (invalid in listOf(
            encoded.replace("614400", "9999999"),
            encoded.replace("schedutil", "unknown"),
            encoded.replace("KM5|", "invalid|"),
            encoded.dropLast(2),
            encoded.replace("4|633600", "0|633600")
        )) {
            assertTrue(runCatching { CpuProfileRecoveryCodec.decode(invalid) }.isFailure)
        }
    }
}
