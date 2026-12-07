package com.sik.sikencrypt

import com.sik.sikencrypt.message_digest.HmacMessageDigest
import com.sik.sikencrypt.message_digest.MD5MessageDigest
import com.sik.sikencrypt.message_digest.SHA256MessageDigest
import com.sik.sikencrypt.message_digest.SM3MessageDigest
import com.sik.sikencrypt.message_digest.SaltedMessageDigest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageDigestUtilsTest {

    @Test
    fun testTypesMetadata() {
        assertEquals(9, MessageDigestTypes.values().size)

        assertType(MessageDigestTypes.MD5, MessageDigestAlgorithm.MD5, MessageDigestMode.PLAIN, false)
        assertType(MessageDigestTypes.SHA256, MessageDigestAlgorithm.SHA256, MessageDigestMode.PLAIN, false)
        assertType(MessageDigestTypes.SM3, MessageDigestAlgorithm.SM3, MessageDigestMode.PLAIN, false)

        assertType(MessageDigestTypes.HMAC_MD5, MessageDigestAlgorithm.MD5, MessageDigestMode.HMAC, true)
        assertType(MessageDigestTypes.HMAC_SHA256, MessageDigestAlgorithm.SHA256, MessageDigestMode.HMAC, true)
        assertType(MessageDigestTypes.HMAC_SM3, MessageDigestAlgorithm.SM3, MessageDigestMode.HMAC, true)

        assertType(MessageDigestTypes.SALTED_MD5, MessageDigestAlgorithm.MD5, MessageDigestMode.SALTED, true)
        assertType(MessageDigestTypes.SALTED_SHA256, MessageDigestAlgorithm.SHA256, MessageDigestMode.SALTED, true)
        assertType(MessageDigestTypes.SALTED_SM3, MessageDigestAlgorithm.SM3, MessageDigestMode.SALTED, true)
    }

    private fun assertType(
        type: MessageDigestTypes,
        algorithm: MessageDigestAlgorithm,
        mode: MessageDigestMode,
        requiresKey: Boolean
    ) {
        assertEquals(algorithm, type.algorithm)
        assertEquals(mode, type.mode)
        assertEquals(requiresKey, type.requiresKey)
        assertEquals(mode == MessageDigestMode.PLAIN, type.isPlain)
        assertEquals(mode == MessageDigestMode.HMAC, type.isHmac)
        assertEquals(mode == MessageDigestMode.SALTED, type.isSalted)
    }

    @Test
    fun testGetPlainModeInstance() {
        assertTrue(MessageDigestUtils.getMode(MessageDigestTypes.MD5) is MD5MessageDigest)
        assertTrue(MessageDigestUtils.getMode(MessageDigestTypes.SHA256) is SHA256MessageDigest)
        assertTrue(MessageDigestUtils.getMode(MessageDigestTypes.SM3) is SM3MessageDigest)
    }

    @Test
    fun testGetHmacModeInstance() {
        assertTrue(MessageDigestUtils.getMode(MessageDigestTypes.HMAC_MD5, TEST_KEY) is HmacMessageDigest)
        assertTrue(MessageDigestUtils.getMode(MessageDigestTypes.HMAC_SHA256, TEST_KEY) is HmacMessageDigest)
        assertTrue(MessageDigestUtils.getMode(MessageDigestTypes.HMAC_SM3, TEST_KEY) is HmacMessageDigest)
    }

    @Test
    fun testGetSaltedModeInstance() {
        assertTrue(MessageDigestUtils.getMode(MessageDigestTypes.SALTED_MD5, TEST_KEY) is SaltedMessageDigest)
        assertTrue(MessageDigestUtils.getMode(MessageDigestTypes.SALTED_SHA256, TEST_KEY) is SaltedMessageDigest)
        assertTrue(MessageDigestUtils.getMode(MessageDigestTypes.SALTED_SM3, TEST_KEY) is SaltedMessageDigest)
    }

    @Test
    fun testGetModeResultMatchesDirectClass() {
        // HMAC 三种类型
        assertEquals(
            HmacMessageDigest(MessageDigestTypes.HMAC_MD5, TEST_KEY).digestToHex(TEST_DATA),
            MessageDigestUtils.getMode(MessageDigestTypes.HMAC_MD5, TEST_KEY).digestToHex(TEST_DATA)
        )
        assertEquals(
            HmacMessageDigest(MessageDigestTypes.HMAC_SHA256, TEST_KEY).digestToHex(TEST_DATA),
            MessageDigestUtils.getMode(MessageDigestTypes.HMAC_SHA256, TEST_KEY).digestToHex(TEST_DATA)
        )
        assertEquals(
            HmacMessageDigest(MessageDigestTypes.HMAC_SM3, TEST_KEY).digestToHex(TEST_DATA),
            MessageDigestUtils.getMode(MessageDigestTypes.HMAC_SM3, TEST_KEY).digestToHex(TEST_DATA)
        )
        // 加盐三种类型
        assertEquals(
            SaltedMessageDigest(MessageDigestTypes.SALTED_MD5, TEST_KEY).digestToHex(TEST_DATA),
            MessageDigestUtils.getMode(MessageDigestTypes.SALTED_MD5, TEST_KEY).digestToHex(TEST_DATA)
        )
        assertEquals(
            SaltedMessageDigest(MessageDigestTypes.SALTED_SHA256, TEST_KEY).digestToHex(TEST_DATA),
            MessageDigestUtils.getMode(MessageDigestTypes.SALTED_SHA256, TEST_KEY).digestToHex(TEST_DATA)
        )
        assertEquals(
            SaltedMessageDigest(MessageDigestTypes.SALTED_SM3, TEST_KEY).digestToHex(TEST_DATA),
            MessageDigestUtils.getMode(MessageDigestTypes.SALTED_SM3, TEST_KEY).digestToHex(TEST_DATA)
        )
        // 加盐摘要盐值位置
        assertEquals(
            SaltedMessageDigest(MessageDigestTypes.SALTED_SM3, TEST_KEY, MessageDigestSaltPosition.SUFFIX)
                .digestToHex(TEST_DATA),
            MessageDigestUtils.getMode(
                MessageDigestTypes.SALTED_SM3,
                TEST_KEY,
                MessageDigestSaltPosition.SUFFIX
            ).digestToHex(TEST_DATA)
        )
    }

    @Test
    fun testPlainTypeWithKeyNotAllowed() {
        listOf(MessageDigestTypes.MD5, MessageDigestTypes.SHA256, MessageDigestTypes.SM3).forEach { type ->
            val exception = assertThrows(EncryptException::class.java) {
                MessageDigestUtils.getMode(type, TEST_KEY)
            }
            assertEquals(EncryptExceptionEnums.KEY_NOT_SUPPORT.message, exception.message)
        }
    }

    @Test
    fun testHmacTypeWithoutKey() {
        listOf(
            MessageDigestTypes.HMAC_MD5,
            MessageDigestTypes.HMAC_SHA256,
            MessageDigestTypes.HMAC_SM3
        ).forEach { type ->
            val exception = assertThrows(EncryptException::class.java) {
                MessageDigestUtils.getMode(type)
            }
            assertEquals(EncryptExceptionEnums.KEY_REQUIRED.message, exception.message)
        }
    }

    @Test
    fun testSaltedTypeWithoutSalt() {
        listOf(
            MessageDigestTypes.SALTED_MD5,
            MessageDigestTypes.SALTED_SHA256,
            MessageDigestTypes.SALTED_SM3
        ).forEach { type ->
            val exception = assertThrows(EncryptException::class.java) {
                MessageDigestUtils.getMode(type)
            }
            assertEquals(EncryptExceptionEnums.KEY_REQUIRED.message, exception.message)
        }
    }

    @Test
    fun testHmacAndSaltedTypeWithEmptyKey() {
        listOf(
            MessageDigestTypes.HMAC_MD5,
            MessageDigestTypes.HMAC_SHA256,
            MessageDigestTypes.HMAC_SM3,
            MessageDigestTypes.SALTED_MD5,
            MessageDigestTypes.SALTED_SHA256,
            MessageDigestTypes.SALTED_SM3
        ).forEach { type ->
            val exception = assertThrows(EncryptException::class.java) {
                MessageDigestUtils.getMode(type, ByteArray(0))
            }
            assertEquals(EncryptExceptionEnums.KEY_EMPTY.message, exception.message)
        }
    }

    @Test
    fun testAllTypesResolvable() {
        MessageDigestTypes.values().forEach { type ->
            if (type.requiresKey) {
                MessageDigestUtils.getMode(type, TEST_KEY)
            } else {
                // 普通摘要不允许传 key，同时要求 key 为 null 时可正常创建
                MessageDigestUtils.getMode(type)
            }
        }
    }

    @Test
    fun testTypesWithoutKeyNotRequired() {
        listOf(MessageDigestTypes.MD5, MessageDigestTypes.SHA256, MessageDigestTypes.SM3).forEach { type ->
            assertFalse(type.requiresKey)
        }
    }
}
