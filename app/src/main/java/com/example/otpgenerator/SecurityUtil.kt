package com.example.otpgenerator

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

object SecurityUtil {

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    fun hashPin(pin: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest("$salt:$pin".toByteArray())
        return Base64.encodeToString(digest, Base64.NO_WRAP)
    }
}