package com.example.alpha.helpers

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

fun String.decrypt(): String {
    val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
    cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec("api.github.com".toByteArray(), "AES"))
    val plainText = cipher.doFinal(Base64.decode(this, Base64.DEFAULT))
    return String(plainText)
}