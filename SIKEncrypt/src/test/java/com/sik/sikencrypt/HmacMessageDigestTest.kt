package com.sik.sikencrypt

import com.sik.sikencrypt.message_digest.HmacMessageDigest
import com.sik.sikencrypt.message_digest.SM3MessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class HmacMessageDigestTest {
    /** RFC 2202 HMAC-MD5 测试用例 1 的密钥 */
    private val rfcMd5Key = ByteArray(16) { 0x0b }

    /** RFC 4231 HMAC-SHA256 测试用例 1 的密钥 */
    private val rfcSha256Key = ByteArray(20) { 0x0b }

    @Test
    fun testHmacMd5() {
        // RFC 2202 测试用例 1
        val hmac = HmacMessageDigest(MessageDigestTypes.HMAC_MD5, rfcMd5Key)
        assertEquals("9294727A3638BB1C13F48EF8158BFC9D", hmac.digestToHex("Hi There".toByteArray()))
    }

    @Test
    fun testHmacMd5Jefe() {
        // RFC 2202 测试用例 2
        val hmac = HmacMessageDigest(MessageDigestTypes.HMAC_MD5, "Jefe".toByteArray())
        assertEquals(
            "750C783E6AB0B503EAA86E310A5DB738",
            hmac.digestToHex("what do ya want for nothing?".toByteArray())
        )
    }

    @Test
    fun testHmacSha256() {
        // RFC 4231 测试用例 1
        val hmac = HmacMessageDigest(MessageDigestTypes.HMAC_SHA256, rfcSha256Key)
        assertEquals(
            "B0344C61D8DB38535CA8AFCEAF0BF12B881DC200C9833DA726E9376C2E32CFF7",
            hmac.digestToHex("Hi There".toByteArray())
        )
    }

    @Test
    fun testHmacSha256Jefe() {
        // RFC 4231 测试用例 2
        val hmac = HmacMessageDigest(MessageDigestTypes.HMAC_SHA256, "Jefe".toByteArray())
        assertEquals(
            "5BDCC146BF60754E6A042426089575C75A003F089D2739839DEC58B964EC3843",
            hmac.digestToHex("what do ya want for nothing?".toByteArray())
        )
    }

    @Test
    fun testHmacSm3() {
        // 与 OpenSSL 3.x / Python hmac('sm3') 结果一致
        val hmac = HmacMessageDigest(MessageDigestTypes.HMAC_SM3, TEST_KEY)
        assertEquals(
            "39FA3F8F8BD2C03634147C5630D26C0C7806D274236944D79BE966EA9BA91665",
            hmac.digestToHex(TEST_DATA)
        )
    }

    @Test
    fun testHmacSm3RfcStyle() {
        val hmac = HmacMessageDigest(MessageDigestTypes.HMAC_SM3, rfcMd5Key)
        assertEquals(
            "12D66C84B4A40AD8035C263E419BD43C7E52FB438B930EBA0C94E34CDB9B63F3",
            hmac.digestToHex("Hi There".toByteArray())
        )
    }

    @Test
    fun testHmacDiffersFromPlain() {
        val hmac = HmacMessageDigest(MessageDigestTypes.HMAC_SM3, TEST_KEY)
        assertNotEquals(SM3MessageDigest().digestToHex(TEST_DATA), hmac.digestToHex(TEST_DATA))
    }

    @Test
    fun testHmacFile() {
        assertFileDigestEquals(HmacMessageDigest(MessageDigestTypes.HMAC_MD5, TEST_KEY), TEST_DATA)
        assertFileDigestEquals(HmacMessageDigest(MessageDigestTypes.HMAC_SHA256, TEST_KEY), TEST_DATA)
        assertFileDigestEquals(HmacMessageDigest(MessageDigestTypes.HMAC_SM3, TEST_KEY), TEST_DATA)
    }

    @Test
    fun testHmacKeyIsCopied() {
        val mutableKey = TEST_KEY.copyOf()
        val hmac = HmacMessageDigest(MessageDigestTypes.HMAC_SM3, mutableKey)
        mutableKey[0] = 0x00
        assertEquals(
            "39FA3F8F8BD2C03634147C5630D26C0C7806D274236944D79BE966EA9BA91665",
            hmac.digestToHex(TEST_DATA)
        )
    }

    @Test
    fun testHmacEmptyKey() {
        val exception = assertThrows(EncryptException::class.java) {
            HmacMessageDigest(MessageDigestTypes.HMAC_SM3, ByteArray(0))
        }
        assertEquals(EncryptExceptionEnums.KEY_EMPTY.message, exception.message)
    }

    @Test
    fun testHmacWrongType() {
        val exception = assertThrows(EncryptException::class.java) {
            HmacMessageDigest(MessageDigestTypes.SM3, TEST_KEY)
        }
        assertEquals(EncryptExceptionEnums.MODE_NOT_SUPPORT.message, exception.message)
    }
}
