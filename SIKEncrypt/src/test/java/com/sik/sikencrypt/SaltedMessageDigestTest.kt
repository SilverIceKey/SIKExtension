package com.sik.sikencrypt

import com.sik.sikencrypt.message_digest.MD5MessageDigest
import com.sik.sikencrypt.message_digest.SHA256MessageDigest
import com.sik.sikencrypt.message_digest.SM3MessageDigest
import com.sik.sikencrypt.message_digest.SaltedMessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class SaltedMessageDigestTest {
    @Test
    fun testSaltedMd5Prefix() {
        // 与 OpenSSL / Python hashlib.md5(salt + data) 结果一致
        val salted = SaltedMessageDigest(
            MessageDigestTypes.SALTED_MD5,
            TEST_KEY,
            MessageDigestSaltPosition.PREFIX
        )
        assertEquals("1B1DD09EF5745E6394C3C4696EEF08AD", salted.digestToHex(TEST_DATA))
    }

    @Test
    fun testSaltedMd5Suffix() {
        val salted = SaltedMessageDigest(
            MessageDigestTypes.SALTED_MD5,
            TEST_KEY,
            MessageDigestSaltPosition.SUFFIX
        )
        assertEquals("7963EDDFB0BB7641D5F9C72FEFACDCCC", salted.digestToHex(TEST_DATA))
    }

    @Test
    fun testSaltedSha256Prefix() {
        val salted = SaltedMessageDigest(
            MessageDigestTypes.SALTED_SHA256,
            TEST_KEY,
            MessageDigestSaltPosition.PREFIX
        )
        assertEquals(
            "82A7DCA38AB03BE02D18036CDB7CD8B42C6E79AF640D14888DA31550355E65AE",
            salted.digestToHex(TEST_DATA)
        )
    }

    @Test
    fun testSaltedSha256Suffix() {
        val salted = SaltedMessageDigest(
            MessageDigestTypes.SALTED_SHA256,
            TEST_KEY,
            MessageDigestSaltPosition.SUFFIX
        )
        assertEquals(
            "9B191CDD86E05B8DC08385C3183F75190F89E5BDDF0664371BE92E6A352DE727",
            salted.digestToHex(TEST_DATA)
        )
    }

    @Test
    fun testSaltedSm3Prefix() {
        val salted = SaltedMessageDigest(
            MessageDigestTypes.SALTED_SM3,
            TEST_KEY,
            MessageDigestSaltPosition.PREFIX
        )
        assertEquals(
            "F3B6C3418F001BF508041DF22A33E35F8B6049EB8E29C13CF5912691EEE6CBE8",
            salted.digestToHex(TEST_DATA)
        )
    }

    @Test
    fun testSaltedSm3Suffix() {
        val salted = SaltedMessageDigest(
            MessageDigestTypes.SALTED_SM3,
            TEST_KEY,
            MessageDigestSaltPosition.SUFFIX
        )
        assertEquals(
            "CC74E7EA37E4E085DF2625785446CD3D236DA3848D9CB5F312C61D11FA45B533",
            salted.digestToHex(TEST_DATA)
        )
    }

    @Test
    fun testDefaultSaltPositionIsPrefix() {
        // 默认盐值在前，与显式 PREFIX 一致
        assertEquals(
            SaltedMessageDigest(MessageDigestTypes.SALTED_SM3, TEST_KEY, MessageDigestSaltPosition.PREFIX)
                .digestToHex(TEST_DATA),
            SaltedMessageDigest(MessageDigestTypes.SALTED_SM3, TEST_KEY).digestToHex(TEST_DATA)
        )
    }

    @Test
    fun testPrefixAndSuffixDiffer() {
        val prefix = SaltedMessageDigest(MessageDigestTypes.SALTED_SM3, TEST_KEY, MessageDigestSaltPosition.PREFIX)
        val suffix = SaltedMessageDigest(MessageDigestTypes.SALTED_SM3, TEST_KEY, MessageDigestSaltPosition.SUFFIX)
        assertNotEquals(prefix.digestToHex(TEST_DATA), suffix.digestToHex(TEST_DATA))
    }

    @Test
    fun testSaltedDiffersFromPlain() {
        assertNotEquals(
            MD5MessageDigest().digestToHex(TEST_DATA),
            SaltedMessageDigest(MessageDigestTypes.SALTED_MD5, TEST_KEY).digestToHex(TEST_DATA)
        )
        assertNotEquals(
            SHA256MessageDigest().digestToHex(TEST_DATA),
            SaltedMessageDigest(MessageDigestTypes.SALTED_SHA256, TEST_KEY).digestToHex(TEST_DATA)
        )
        assertNotEquals(
            SM3MessageDigest().digestToHex(TEST_DATA),
            SaltedMessageDigest(MessageDigestTypes.SALTED_SM3, TEST_KEY).digestToHex(TEST_DATA)
        )
    }

    @Test
    fun testSaltedEqualsPlainDigestOfConcatenatedData() {
        // 与普通摘要手动拼接盐值的结果交叉校验
        assertEquals(
            MD5MessageDigest().digestToHex(TEST_KEY + TEST_DATA),
            SaltedMessageDigest(MessageDigestTypes.SALTED_MD5, TEST_KEY).digestToHex(TEST_DATA)
        )
        assertEquals(
            SHA256MessageDigest().digestToHex(TEST_KEY + TEST_DATA),
            SaltedMessageDigest(MessageDigestTypes.SALTED_SHA256, TEST_KEY).digestToHex(TEST_DATA)
        )
        assertEquals(
            SM3MessageDigest().digestToHex(TEST_KEY + TEST_DATA),
            SaltedMessageDigest(MessageDigestTypes.SALTED_SM3, TEST_KEY).digestToHex(TEST_DATA)
        )
        // 盐值在后的手动拼接结果
        assertEquals(
            MD5MessageDigest().digestToHex(TEST_DATA + TEST_KEY),
            SaltedMessageDigest(
                MessageDigestTypes.SALTED_MD5,
                TEST_KEY,
                MessageDigestSaltPosition.SUFFIX
            ).digestToHex(TEST_DATA)
        )
        assertEquals(
            SM3MessageDigest().digestToHex(TEST_DATA + TEST_KEY),
            SaltedMessageDigest(
                MessageDigestTypes.SALTED_SM3,
                TEST_KEY,
                MessageDigestSaltPosition.SUFFIX
            ).digestToHex(TEST_DATA)
        )
    }

    @Test
    fun testSaltedFile() {
        assertFileDigestEquals(SaltedMessageDigest(MessageDigestTypes.SALTED_MD5, TEST_KEY), TEST_DATA)
        assertFileDigestEquals(SaltedMessageDigest(MessageDigestTypes.SALTED_SHA256, TEST_KEY), TEST_DATA)
        assertFileDigestEquals(SaltedMessageDigest(MessageDigestTypes.SALTED_SM3, TEST_KEY), TEST_DATA)
    }

    @Test
    fun testSaltIsCopied() {
        val mutableSalt = TEST_KEY.copyOf()
        val salted = SaltedMessageDigest(MessageDigestTypes.SALTED_SM3, mutableSalt)
        mutableSalt[0] = 0x00
        assertEquals(
            "F3B6C3418F001BF508041DF22A33E35F8B6049EB8E29C13CF5912691EEE6CBE8",
            salted.digestToHex(TEST_DATA)
        )
    }

    @Test
    fun testSaltedEmptySalt() {
        val exception = assertThrows(EncryptException::class.java) {
            SaltedMessageDigest(MessageDigestTypes.SALTED_SM3, ByteArray(0))
        }
        assertEquals(EncryptExceptionEnums.KEY_EMPTY.message, exception.message)
    }

    @Test
    fun testSaltedWrongType() {
        val exception = assertThrows(EncryptException::class.java) {
            SaltedMessageDigest(MessageDigestTypes.SM3, TEST_KEY)
        }
        assertEquals(EncryptExceptionEnums.MODE_NOT_SUPPORT.message, exception.message)
    }
}
