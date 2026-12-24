package com.example.data

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * On-device salted PBKDF2WithHmacSHA256 credential manager for the Admin Login.
 * Never stores plaintext passwords or hardcoded credentials.
 */
class AdminSecurityManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isConfigured(): Boolean {
        val hash = prefs.getString(KEY_HASH, null)
        val salt = prefs.getString(KEY_SALT, null)
        return !hash.isNullOrBlank() && !salt.isNullOrBlank()
    }

    fun getAccountInfo(): AdminAccountInfo? {
        if (!isConfigured()) return null
        return AdminAccountInfo(
            displayName = prefs.getString(KEY_NAME, "School Admin") ?: "School Admin",
            username = prefs.getString(KEY_USERNAME, "") ?: "",
        )
    }

    fun remainingLockoutSeconds(): Int {
        val until = prefs.getLong(KEY_LOCKOUT_UNTIL, 0L)
        val diffMs = until - System.currentTimeMillis()
        return if (diffMs > 0L) ((diffMs + 999L) / 1000L).toInt() else 0
    }

    fun setupAdmin(displayName: String, username: String, password: CharArray): Result<AdminAccountInfo> {
        val cleanName = displayName.trim()
        val cleanUser = username.trim().lowercase()
        if (isConfigured()) {
            return Result.failure(IllegalStateException("Admin account is already set up on this device."))
        }
        if (cleanName.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter admin name."))
        }
        if (cleanUser.length < 3) {
            return Result.failure(IllegalArgumentException("Username or email must be at least 3 characters."))
        }
        if (password.size < MIN_PASSWORD_LENGTH) {
            return Result.failure(IllegalArgumentException("Password must be at least $MIN_PASSWORD_LENGTH characters."))
        }
        persistCredentials(cleanName, cleanUser, password)
        return Result.success(AdminAccountInfo(displayName = cleanName, username = cleanUser))
    }

    fun verifyLogin(username: String, password: CharArray): Result<AdminAccountInfo> {
        val lockout = remainingLockoutSeconds()
        if (lockout > 0) {
            return Result.failure(IllegalStateException("Too many attempts. Try again in ${lockout}s."))
        }
        val storedUser = prefs.getString(KEY_USERNAME, null)
        val storedSalt = prefs.getString(KEY_SALT, null)
        val storedHash = prefs.getString(KEY_HASH, null)
        val iterations = prefs.getInt(KEY_ITERATIONS, PBKDF2_ITERATIONS)

        if (storedUser.isNullOrBlank() || storedSalt.isNullOrBlank() || storedHash.isNullOrBlank()) {
            return Result.failure(IllegalStateException("Admin account has not been set up yet."))
        }

        val saltBytes = Base64.decode(storedSalt, Base64.NO_WRAP)
        val expectedHash = Base64.decode(storedHash, Base64.NO_WRAP)
        val computedHash = deriveHash(password, saltBytes, iterations)
        val userMatches = storedUser.equals(username.trim().lowercase(), ignoreCase = true)
        val passMatches = MessageDigest.isEqual(expectedHash, computedHash)

        if (!userMatches || !passMatches) {
            val attempts = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
            if (attempts >= MAX_FAILED_ATTEMPTS) {
                prefs.edit()
                    .putInt(KEY_FAILED_ATTEMPTS, 0)
                    .putLong(KEY_LOCKOUT_UNTIL, System.currentTimeMillis() + LOCKOUT_DURATION_MS)
                    .apply()
                return Result.failure(IllegalStateException("Too many failed attempts. Locked for 30 seconds."))
            } else {
                prefs.edit().putInt(KEY_FAILED_ATTEMPTS, attempts).apply()
                val left = MAX_FAILED_ATTEMPTS - attempts
                return Result.failure(IllegalArgumentException("Invalid credentials. $left attempt(s) remaining."))
            }
        }

        prefs.edit()
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()

        val name = prefs.getString(KEY_NAME, "School Admin") ?: "School Admin"
        return Result.success(AdminAccountInfo(displayName = name, username = storedUser))
    }

    fun updateProfile(displayName: String, username: String): Result<AdminAccountInfo> {
        val cleanName = displayName.trim()
        val cleanUser = username.trim().lowercase()
        if (cleanName.isBlank() || cleanUser.length < 3) {
            return Result.failure(IllegalArgumentException("Enter a valid name and username (min 3 characters)."))
        }
        prefs.edit()
            .putString(KEY_NAME, cleanName)
            .putString(KEY_USERNAME, cleanUser)
            .apply()
        return Result.success(AdminAccountInfo(displayName = cleanName, username = cleanUser))
    }

    fun changePassword(currentPassword: CharArray, newPassword: CharArray): Result<Unit> {
        if (newPassword.size < MIN_PASSWORD_LENGTH) {
            return Result.failure(IllegalArgumentException("New password must be at least $MIN_PASSWORD_LENGTH characters."))
        }
        val storedUser = prefs.getString(KEY_USERNAME, "") ?: ""
        val storedName = prefs.getString(KEY_NAME, "School Admin") ?: "School Admin"
        val check = verifyLogin(storedUser, currentPassword)
        if (check.isFailure) {
            return Result.failure(IllegalArgumentException("Current password is incorrect."))
        }
        persistCredentials(storedName, storedUser, newPassword)
        return Result.success(Unit)
    }

    private fun persistCredentials(displayName: String, username: String, password: CharArray) {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val hash = deriveHash(password, salt, PBKDF2_ITERATIONS)
        prefs.edit()
            .putString(KEY_NAME, displayName)
            .putString(KEY_USERNAME, username)
            .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .putInt(KEY_ITERATIONS, PBKDF2_ITERATIONS)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKOUT_UNTIL, 0L)
            .apply()
    }

    private fun deriveHash(password: CharArray, salt: ByteArray, iterations: Int): ByteArray {
        val spec = PBEKeySpec(password, salt, iterations, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    companion object {
        private const val PREFS_NAME = "gvm_admin_security_prefs"
        private const val KEY_NAME = "admin_name"
        private const val KEY_USERNAME = "admin_username"
        private const val KEY_SALT = "admin_salt"
        private const val KEY_HASH = "admin_hash"
        private const val KEY_ITERATIONS = "admin_iterations"
        private const val KEY_FAILED_ATTEMPTS = "failed_attempts"
        private const val KEY_LOCKOUT_UNTIL = "lockout_until"
        private const val SALT_BYTES = 16
        private const val KEY_LENGTH_BITS = 256
        private const val PBKDF2_ITERATIONS = 100_000
        private const val MIN_PASSWORD_LENGTH = 6
        private const val MAX_FAILED_ATTEMPTS = 5
        private const val LOCKOUT_DURATION_MS = 30_000L
    }
}
