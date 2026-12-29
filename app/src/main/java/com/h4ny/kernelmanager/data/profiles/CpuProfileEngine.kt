package com.h4ny.kernelmanager.data.profiles

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * One application-owned, serialized engine. The durable same-boot original
 * and pending marker are verified before any changing transaction.
 */
internal class CpuProfileEngine(
    private val backend: CpuProfileBackend,
    private val store: CpuProfileRecoveryStore = InMemoryCpuProfileRecoveryStore()
) {
    private val lock = Mutex()

    suspend fun inspect(): CpuProfileInspection = lock.withLock {
        val live = read()
        try {
            val saved = loadFor(live)
            CpuProfileInspection(
                live, live != null && saved != null,
                saved?.pending == true
            )
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            CpuProfileInspection(live, false, true, storageError = true)
        }
    }

    suspend fun apply(profile: CpuProfile): CpuProfileResult = lock.withLock {
        currentCoroutineContext().ensureActive()
        val before = read()
            ?: return@withLock CpuProfileResult(CpuProfileStatus.UNAVAILABLE, null)
        val saved = try {
            loadFor(before)
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            return@withLock CpuProfileResult(CpuProfileStatus.STORAGE_ERROR, before)
        }
        if (saved?.pending == true) {
            return@withLock CpuProfileResult(CpuProfileStatus.RECOVERY_REQUIRED, before)
        }
        if (!before.supports(profile.settings)) {
            return@withLock CpuProfileResult(CpuProfileStatus.INVALID_TARGET, before)
        }
        if (before.settings == profile.settings) {
            return@withLock CpuProfileResult(CpuProfileStatus.ALREADY_MATCHES, before)
        }
        currentCoroutineContext().ensureActive()
        withContext(NonCancellable) {
            val record = saved ?: CpuProfileRecoveryRecord(before.bootId, before.settings, false)
            perform(before, profile.settings, CpuProfileStatus.APPLIED, record, saved)
        }
    }

    suspend fun restoreOriginal(): CpuProfileResult = lock.withLock {
        currentCoroutineContext().ensureActive()
        val before = read()
            ?: return@withLock CpuProfileResult(CpuProfileStatus.UNAVAILABLE, null)
        val saved = try {
            loadFor(before)
        } catch (error: CancellationException) {
            throw error
        } catch (_: Exception) {
            return@withLock CpuProfileResult(CpuProfileStatus.STORAGE_ERROR, before)
        } ?: return@withLock CpuProfileResult(CpuProfileStatus.NO_ORIGINAL, before)
        if (!before.supports(saved.settings)) {
            return@withLock CpuProfileResult(CpuProfileStatus.INVALID_TARGET, before)
        }
        currentCoroutineContext().ensureActive()
        withContext(NonCancellable) {
            perform(before, saved.settings, CpuProfileStatus.RESTORED, saved, saved)
        }
    }

    private suspend fun loadFor(live: CpuProfileSnapshot?): CpuProfileRecoveryRecord? {
        val saved = store.load()
        // Discard a previous boot only after a validated live boot ID is observed.
        if (live != null && saved != null && saved.bootId != live.bootId) {
            store.save(null)
            return null
        }
        return saved
    }

    private suspend fun perform(
        before: CpuProfileSnapshot,
        target: Map<CpuPolicyId, CpuSettings>,
        success: CpuProfileStatus,
        record: CpuProfileRecoveryRecord,
        previous: CpuProfileRecoveryRecord?
    ): CpuProfileResult {
        try {
            store.save(record.copy(pending = true))
        } catch (_: Exception) {
            return CpuProfileResult(CpuProfileStatus.STORAGE_ERROR, before)
        }
        val outcome = transact(before, target, success)
        if (outcome.status == CpuProfileStatus.ROLLBACK_UNCERTAIN) return outcome
        try {
            // A successful explicit recovery clears the record. A verified
            // rollback restores the prior record (including pending recovery).
            val next = when (outcome.status) {
                CpuProfileStatus.APPLIED -> record.copy(pending = false)
                CpuProfileStatus.RESTORED -> null
                else -> previous
            }
            store.save(next)
        } catch (_: Exception) {
            return CpuProfileResult(CpuProfileStatus.STORAGE_ERROR, outcome.snapshot)
        }
        return outcome
    }

    private suspend fun read(): CpuProfileSnapshot? = try {
        backend.read()?.takeIf { it.isReference() }
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Exception) {
        null
    }

    private suspend fun transact(
        before: CpuProfileSnapshot,
        target: Map<CpuPolicyId, CpuSettings>,
        success: CpuProfileStatus
    ): CpuProfileResult {
        val attempt = move(before, target)
        val live = read()
        if (attempt == CpuWriteResult.VERIFIED &&
            live != null && live.bootId == before.bootId && live.settings == target
        ) {
            return CpuProfileResult(success, live)
        }

        // Re-read before rollback instead of assuming where a failed write stopped.
        val undo = if (live != null && live.bootId == before.bootId &&
            live.supports(before.settings)
        ) {
            move(live, before.settings)
        } else CpuWriteResult.UNKNOWN

        val restored = read()
        val verified = attempt != CpuWriteResult.UNKNOWN &&
            undo == CpuWriteResult.VERIFIED &&
            restored != null && restored.bootId == before.bootId &&
            restored.settings == before.settings

        return CpuProfileResult(
            if (verified) CpuProfileStatus.ROLLED_BACK
            else CpuProfileStatus.ROLLBACK_UNCERTAIN,
            restored
        )
    }

    private suspend fun move(
        from: CpuProfileSnapshot,
        target: Map<CpuPolicyId, CpuSettings>
    ): CpuWriteResult {
        if (!from.supports(target)) return CpuWriteResult.REJECTED
        for (id in CpuPolicyId.entries) {
            var current = from.settings.getValue(id)
            val desired = target.getValue(id)
            // Do not temporarily invert min/max when moving between ranges.
            val fields = if (desired.minKhz > current.maxKhz) {
                listOf(CpuSettingField.MAX, CpuSettingField.MIN, CpuSettingField.GOVERNOR)
            } else {
                listOf(CpuSettingField.MIN, CpuSettingField.MAX, CpuSettingField.GOVERNOR)
            }
            for (field in fields) {
                val next = when (field) {
                    CpuSettingField.MIN -> current.copy(minKhz = desired.minKhz)
                    CpuSettingField.MAX -> current.copy(maxKhz = desired.maxKhz)
                    CpuSettingField.GOVERNOR -> current.copy(governor = desired.governor)
                }
                if (next == current) continue
                val value = when (field) {
                    CpuSettingField.MIN -> next.minKhz.toString()
                    CpuSettingField.MAX -> next.maxKhz.toString()
                    CpuSettingField.GOVERNOR -> next.governor
                }
                val result = try {
                    backend.write(from.bootId, id, current, field, value)
                } catch (_: Exception) {
                    CpuWriteResult.UNKNOWN
                }
                if (result != CpuWriteResult.VERIFIED) return result
                current = next
            }
        }
        return CpuWriteResult.VERIFIED
    }
}
