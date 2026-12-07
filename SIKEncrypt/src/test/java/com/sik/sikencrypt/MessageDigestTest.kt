package com.sik.sikencrypt

import com.sik.sikencrypt.message_digest.MD5MessageDigest
import com.sik.sikencrypt.message_digest.SHA256MessageDigest
import com.sik.sikencrypt.message_digest.SM3MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class MessageDigestTest {
    @Test
    fun testMD5() {
        val md5 = MD5MessageDigest()
        assertEquals("900150983CD24FB0D6963F7D28E17F72", md5.digestToHex("abc".toByteArray()))
    }

    @Test
    fun testSHA256() {
        val sha256 = SHA256MessageDigest()
        assertEquals(
            "BA7816BF8F01CFEA414140DE5DAE2223B00361A396177A9CB410FF61F20015AD",
            sha256.digestToHex("abc".toByteArray())
        )
    }

    @Test
    fun testSM3() {
        val sm3 = SM3MessageDigest()
        assertEquals(
            "66C7F0F462EEEDD9D1F2D46BDC10E4E24167C4875CF2F7A2297DA02B8F4BA8E0",
            sm3.digestToHex("abc".toByteArray())
        )
    }

    @Test
    fun testEmptyData() {
        assertEquals("D41D8CD98F00B204E9800998ECF8427E", MD5MessageDigest().digestToHex(ByteArray(0)))
        assertEquals(
            "E3B0C44298FC1C149AFBF4C8996FB92427AE41E4649B934CA495991B7852B855",
            SHA256MessageDigest().digestToHex(ByteArray(0))
        )
        assertEquals(
            "1AB21D8355CFA17F8E61194831E81A8F22BEC8C728FEFB747ED035EB5082AA2B",
            SM3MessageDigest().digestToHex(ByteArray(0))
        )
    }

    @Test
    fun testDigestBytes() {
        val sm3 = SM3MessageDigest()
        val bytes = sm3.digest("abc".toByteArray())
        assertEquals(32, bytes.size)
        assertEquals(sm3.digestToHex("abc".toByteArray()), bytes.joinToString("") { "%02X".format(it) })
    }

    @Test
    fun testDigestFile() {
        assertFileDigestEquals(MD5MessageDigest(), "abc".toByteArray())
        assertFileDigestEquals(SHA256MessageDigest(), "abc".toByteArray())
        assertFileDigestEquals(SM3MessageDigest(), TEST_DATA)
    }

    @Test
    fun testDigestFileNotFound() {
        val exception = assertThrows(EncryptException::class.java) {
            SM3MessageDigest().digestFile("Z:/not-exist-sikencrypt/sikencrypt-digest.txt")
        }
        assertEquals(EncryptExceptionEnums.FILE_NOT_FOUND.message, exception.message)
    }

    @Test
    fun testPlainGetMode() {
        assertEquals(
            "900150983CD24FB0D6963F7D28E17F72",
            MessageDigestUtils.getMode(MessageDigestTypes.MD5).digestToHex("abc".toByteArray())
        )
        assertEquals(
            "BA7816BF8F01CFEA414140DE5DAE2223B00361A396177A9CB410FF61F20015AD",
            MessageDigestUtils.getMode(MessageDigestTypes.SHA256).digestToHex("abc".toByteArray())
        )
        assertEquals(
            "66C7F0F462EEEDD9D1F2D46BDC10E4E24167C4875CF2F7A2297DA02B8F4BA8E0",
            MessageDigestUtils.getMode(MessageDigestTypes.SM3).digestToHex("abc".toByteArray())
        )
    }

    @Test
    fun testPlainGetModeNotAllowedKey() {
        val exception = assertThrows(EncryptException::class.java) {
            MessageDigestUtils.getMode(MessageDigestTypes.SM3, TEST_KEY)
        }
        assertEquals(EncryptExceptionEnums.KEY_NOT_SUPPORT.message, exception.message)
    }
}
