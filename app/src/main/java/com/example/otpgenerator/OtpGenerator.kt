package com.example.otpgenerator

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Locale
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

object OtpGenerator {

    // Время жизни кода: 60000 мс = 1 минута
    const val OTP_TTL_MS = 60_000L

    private const val HMAC_ALGORITHM = "HmacSHA256"
    private const val CODE_MODULUS = 1_000_000

    private val random = SecureRandom()

    // Ключ генерации выводится из пароля, заданного при создании профиля
    private fun deriveKey(secret: String): ByteArray {
        return MessageDigest.getInstance("SHA-256")
            .digest(secret.toByteArray(Charsets.UTF_8))
    }

    fun generate(secret: String, previousCode: String? = null): String {
        var code: String
        do {
            val nonce = ByteArray(16)
            random.nextBytes(nonce)
            code = computeCode(secret, nonce, System.nanoTime())
        } while (code == previousCode)
        return code
    }

    // Код = HMAC-SHA256(ключ из пароля, nonce || время), усечение до 6 цифр
    private fun computeCode(secret: String, nonce: ByteArray, timeNs: Long): String {
        val mac = Mac.getInstance(HMAC_ALGORITHM)
        mac.init(SecretKeySpec(deriveKey(secret), HMAC_ALGORITHM))
        mac.update(nonce)
        mac.update(timeNs.toString().toByteArray(Charsets.UTF_8))
        val digest = mac.doFinal()

        // Динамическое усечение по схеме RFC 4226
        val offset = digest[digest.size - 1].toInt() and 0x0F
        val binary = ((digest[offset].toInt() and 0x7F) shl 24) or
                ((digest[offset + 1].toInt() and 0xFF) shl 16) or
                ((digest[offset + 2].toInt() and 0xFF) shl 8) or
                (digest[offset + 3].toInt() and 0xFF)

        return String.format(Locale.US, "%06d", binary % CODE_MODULUS)
    }

    // Отпечаток ключа: виден на экране, меняется при смене пароля
    fun keyFingerprint(secret: String): String {
        return deriveKey(secret).take(3)
            .joinToString("") { String.format(Locale.US, "%02X", it) }
    }
}