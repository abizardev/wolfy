package com.abizar.wolfy.data.local

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

enum class PinValidationError {
    NONE,
    NOT_SIX_DIGITS,
    SEQUENTIAL_123456
}

data class PinLockoutStatus(
    val isLockedOut: Boolean,
    val remainingSeconds: Int,
    val failedAttempts: Int
)

/**
 * Cryptographic PIN manager for Wolfy:
 * - 6 ASCII digits only
 * - Forbids "123456" (allows repeated digits like "111111" per user specification)
 * - No default or backdoor PIN
 * - Random 16-byte salt + PBKDF2WithHmacSHA256 (10,000 iterations)
 * - 5 failed attempts trigger a persistent 30-second cooldown lockout
 */
object PinSecurityManager {
    const val PIN_LENGTH = 6
    const val MAX_FAILED_ATTEMPTS = 5
    const val LOCKOUT_DURATION_MS = 30_000L
    private const val PBKDF2_ITERATIONS = 10_000
    private const val KEY_LENGTH_BITS = 256
    private val random = SecureRandom()

    fun validateNewPin(pin: String): PinValidationError {
        if (pin.length != PIN_LENGTH || !pin.all { it in '0'..'9' }) {
            return PinValidationError.NOT_SIX_DIGITS
        }
        if (pin == "123456") {
            return PinValidationError.SEQUENTIAL_123456
        }
        return PinValidationError.NONE
    }

    fun hashPin(pin: String): Pair<String, String> {
        val salt = ByteArray(16)
        random.nextBytes(salt)
        val hashBytes = pbkdf2(pin, salt)
        val hashB64 = Base64.encodeToString(hashBytes, Base64.NO_WRAP)
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        return hashB64 to saltB64
    }

    fun verifyPin(pin: String, storedHashB64: String, storedSaltB64: String): Boolean {
        if (pin.length != PIN_LENGTH || !pin.all { it in '0'..'9' }) return false
        if (storedHashB64.isBlank() || storedSaltB64.isBlank()) return false
        return try {
            val salt = Base64.decode(storedSaltB64, Base64.NO_WRAP)
            val expectedHash = Base64.decode(storedHashB64, Base64.NO_WRAP)
            val candidateHash = pbkdf2(pin, salt)
            MessageDigest.isEqual(candidateHash, expectedHash)
        } catch (_: Exception) {
            false
        }
    }

    fun lockoutStatus(
        failedAttempts: Int,
        lockoutUntilMillis: Long,
        nowMillis: Long = System.currentTimeMillis()
    ): PinLockoutStatus {
        val remainingMs = (lockoutUntilMillis - nowMillis).coerceAtLeast(0L)
        return if (remainingMs > 0L) {
            val secs = ((remainingMs + 999L) / 1000L).toInt().coerceAtLeast(1)
            PinLockoutStatus(isLockedOut = true, remainingSeconds = secs, failedAttempts = failedAttempts)
        } else {
            PinLockoutStatus(isLockedOut = false, remainingSeconds = 0, failedAttempts = failedAttempts)
        }
    }

    fun nextStateAfterFailure(
        currentFailures: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<Int, Long> {
        val nextFailures = currentFailures + 1
        return if (nextFailures >= MAX_FAILED_ATTEMPTS) {
            // Reset attempt counter upon triggering cooldown, lock for 30s
            0 to (nowMillis + LOCKOUT_DURATION_MS)
        } else {
            nextFailures to 0L
        }
    }

    private fun pbkdf2(pin: String, salt: ByteArray): ByteArray {
        return try {
            val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
            val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            factory.generateSecret(spec).encoded
        } catch (_: Exception) {
            // Fallback key stretching if algorithm unavailable on older host JVMs
            val md = MessageDigest.getInstance("SHA-256")
            var digest = md.digest(salt + pin.toByteArray(Charsets.UTF_8))
            repeat(PBKDF2_ITERATIONS) {
                md.reset()
                digest = md.digest(digest + salt)
            }
            digest
        }
    }
}
