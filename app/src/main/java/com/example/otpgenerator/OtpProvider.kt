package com.example.otpgenerator

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Bundle

class OtpProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "com.example.otpgenerator.otpprovider"
        const val METHOD_GET_OTP = "get_otp"

        const val KEY_CODE = "code"
        const val KEY_EXPIRES_AT = "expires_at"
        const val KEY_TTL_MS = "ttl_ms"
    }

    override fun onCreate(): Boolean = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        if (method != METHOD_GET_OTP) return null

        val ctx = context ?: return null
        val prefs = ctx.getSharedPreferences(MainActivity.PREFS_NAME, Context.MODE_PRIVATE)

        val code = prefs.getString(MainActivity.KEY_CURRENT_OTP, null)
        val expiresAt = prefs.getLong(MainActivity.KEY_OTP_EXPIRES_AT, 0L)
        val now = System.currentTimeMillis()

        val result = Bundle()
        result.putLong(KEY_TTL_MS, OtpGenerator.OTP_TTL_MS)

        if (!code.isNullOrEmpty() && now < expiresAt) {
            // Код ещё жив — отдаём его проверяющему приложению
            result.putString(KEY_CODE, code)
            result.putLong(KEY_EXPIRES_AT, expiresAt)
        } else {
            // Кода нет или он просрочен — стираем и отдаём пустой ответ
            prefs.edit()
                .remove(MainActivity.KEY_CURRENT_OTP)
                .remove(MainActivity.KEY_OTP_EXPIRES_AT)
                .apply()

            result.putString(KEY_CODE, null)
            result.putLong(KEY_EXPIRES_AT, 0L)
        }

        return result
    }

    // Табличные методы не используются, но их требует ContentProvider
    override fun query(
        uri: Uri,
        projection: Array<String>?,
        selection: String?,
        selectionArgs: Array<String>?,
        sortOrder: String?
    ): Cursor? = null

    override fun getType(uri: Uri): String? = null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<String>?
    ): Int = 0
}