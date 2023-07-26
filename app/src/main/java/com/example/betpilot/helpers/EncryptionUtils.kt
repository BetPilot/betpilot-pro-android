package com.example.betpilot.helpers

import android.os.Build
import android.util.Base64
import androidx.annotation.RequiresApi
import java.io.UnsupportedEncodingException
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.util.*
import javax.crypto.Cipher
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec


@RequiresApi(Build.VERSION_CODES.O)
fun String.decrypt(secretKey: String): String {
    val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
    val decodedBase64 = decodeBase64(this)
    val keySpec = getKeyFor(secretKey)
    cipher.init(Cipher.DECRYPT_MODE, keySpec, IvParameterSpec(ByteArray(16)))
    val plainText = cipher.doFinal(decodedBase64)
    return String(plainText)
}


fun String.decrypt1(secretKey: String): String {
    val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
    val decodedBase64 =  Base64.decode(this, Base64.DEFAULT)
    val keySpec = getKeyFor(secretKey)
    cipher.init(Cipher.DECRYPT_MODE, keySpec, IvParameterSpec(ByteArray(16)))
    val plainText = cipher.doFinal(decodedBase64)
    return String(plainText)
}

@RequiresApi(Build.VERSION_CODES.O)
fun String.encrypt(secretKey: String): String {
    val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
    val keySpec = getKeyFor(secretKey)
    cipher.init(Cipher.ENCRYPT_MODE, keySpec, IvParameterSpec(ByteArray(16)))
    return encodeBase64(cipher.doFinal(this.toByteArray())).toString()
}

fun String.encrypt1(secretKey: String): String {
    val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
    val keySpec = getKeyFor(secretKey)
    cipher.init(Cipher.ENCRYPT_MODE, keySpec, IvParameterSpec(ByteArray(16)))
    return Base64.encodeToString(cipher.doFinal(this.toByteArray()), Base64.DEFAULT).toString()
}

fun String.decodeHex(): ByteArray {
    check(length % 2 == 0) { "Must have an even length" }

    val byteIterator = chunkedSequence(2)
        .map { it.toInt(16).toByte() }
        .iterator()

    return ByteArray(length / 2) { byteIterator.next() }
}

@RequiresApi(Build.VERSION_CODES.O)
fun decodeBase64(decodeString: String): ByteArray {
    return try {
        Base64.decode(decodeString, Base64.DEFAULT)
    } catch (e: Exception) {
        // if build is greater or equal to "O" or is equal to 0 (zero) which means it is not a device (i.e. unit test).
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O || android.os.Build.VERSION.SDK_INT == 0) {
            java.util.Base64.getDecoder().decode(decodeString)
        } else {
            throw e;
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
fun encodeBase64(encodeByteArray: ByteArray): String? {
    return try {
        Base64.encodeToString(encodeByteArray, Base64.DEFAULT)
    } catch (e: Exception) {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O || android.os.Build.VERSION.SDK_INT == 0) {
            java.util.Base64.getEncoder().encodeToString(encodeByteArray)
        } else {
            throw e;
        }
    }
}


fun getKeyFor(myKey: String): SecretKeySpec? {
    var sha: MessageDigest? = null
    var key: ByteArray?
    val secretKey: SecretKeySpec
    try {
        key = myKey.toByteArray(charset("UTF-8"))
        sha = MessageDigest.getInstance("SHA-1")
        key = sha.digest(key)
        key = Arrays.copyOf(key, 16)
        secretKey = SecretKeySpec(key, "AES")
        return secretKey
    } catch (e: NoSuchAlgorithmException) {
        e.printStackTrace()
        return null
    } catch (e: UnsupportedEncodingException) {
        e.printStackTrace()
        return null
    }
}
