package com.example.alpha

import com.example.alpha.helpers.decodeHex
import com.example.alpha.helpers.decrypt
import com.example.alpha.helpers.encrypt
import org.junit.Assert.*
import org.junit.Test

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
class ExampleUnitTest {
    @Test
    fun addition_isCorrect() {
        assertEquals(4, 2 + 2)
    }

    @Test
    fun shouldEncryptAndDecryptGivenData() {
        val secretKey = "api.github.com"
        val stringToEncrypt = "https://google.com"

        val encryptedValue = stringToEncrypt.encrypt(secretKey)
        println("encryptedValue: $encryptedValue")
        val decryptedValue = encryptedValue.decrypt(secretKey)
        println("decryptedValue: $decryptedValue")

        assertEquals(stringToEncrypt, decryptedValue)
    }
}
