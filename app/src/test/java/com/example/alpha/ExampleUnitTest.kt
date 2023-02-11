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

    @Test
    fun getEncryptedValuesFor() {
        val secretKey = "api.github.com"
        val stringsToEncrypt = listOf(
            "https://clicker-skpts-001.web.app/",
            "ed23d300-cdca-8504-cef4cf787dbf-book-script-old-diamond-v3.js",
            "bestSocket",
            "app.js",
            "https://cdnjs.cloudflare.com/ajax/libs/socket.io/4.1.3/socket.io.min.js",
            "clk-baknd.herokuapp.com",
            "https://clk-baknd.onrender.com",
        )


        for (toEncrypt in stringsToEncrypt) {
            println("string value: $toEncrypt")
            val encryptedValue = toEncrypt.encrypt(secretKey)
            println("encryptedValue: $encryptedValue")
        }
    }
}
