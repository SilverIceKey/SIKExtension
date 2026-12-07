package com.sik.sikencrypt

import com.sik.sikencrypt.message_digest.HmacMessageDigest
import com.sik.sikencrypt.message_digest.MD5MessageDigest
import com.sik.sikencrypt.message_digest.SHA256MessageDigest
import com.sik.sikencrypt.message_digest.SM3MessageDigest
import com.sik.sikencrypt.message_digest.SaltedMessageDigest

/**
 * 信息摘要生成工具类
 *
 * 普通摘要直接调用 [getMode]；
 * HMAC 摘要或加盐摘要通过 `key` 参数传入密钥/盐值。
 */
object MessageDigestUtils {
    /**
     * 获取信息摘要类型
     *
     * 示例：
     * ```kotlin
     * // 普通摘要
     * MessageDigestUtils.getMode(MessageDigestTypes.SM3)
     * // HMAC 摘要
     * MessageDigestUtils.getMode(MessageDigestTypes.HMAC_SM3, key = "key".toByteArray())
     * // 加盐摘要，盐值在前
     * MessageDigestUtils.getMode(
     *     MessageDigestTypes.SALTED_SM3,
     *     key = "salt".toByteArray(),
     *     saltPosition = MessageDigestSaltPosition.PREFIX
     * )
     * // 加盐摘要，盐值在后
     * MessageDigestUtils.getMode(
     *     MessageDigestTypes.SALTED_SM3,
     *     key = "salt".toByteArray(),
     *     saltPosition = MessageDigestSaltPosition.SUFFIX
     * )
     * ```
     *
     * @param messageDigestTypes 摘要类型
     * @param key HMAC 摘要的密钥或加盐摘要的盐值，普通摘要不能传入
     * @param saltPosition 加盐摘要的盐值拼接位置，仅对加盐摘要生效
     * @return 信息摘要接口
     * @throws EncryptException 普通摘要传入了密钥、HMAC/加盐摘要未传入密钥或类型不合法时抛出
     */
    @JvmStatic
    @JvmOverloads
    fun getMode(
        messageDigestTypes: MessageDigestTypes,
        key: ByteArray? = null,
        saltPosition: MessageDigestSaltPosition = MessageDigestSaltPosition.PREFIX,
    ): IMessageDigest {
        return when (messageDigestTypes.mode) {
            MessageDigestMode.PLAIN -> {
                if (key != null) {
                    throw EncryptException(EncryptExceptionEnums.KEY_NOT_SUPPORT)
                }
                when (messageDigestTypes) {
                    MessageDigestTypes.MD5 -> MD5MessageDigest()
                    MessageDigestTypes.SHA256 -> SHA256MessageDigest()
                    MessageDigestTypes.SM3 -> SM3MessageDigest()
                    else -> throw EncryptException(EncryptExceptionEnums.MODE_NOT_SUPPORT)
                }
            }

            MessageDigestMode.HMAC -> {
                HmacMessageDigest(messageDigestTypes, requireKey(key))
            }

            MessageDigestMode.SALTED -> {
                SaltedMessageDigest(messageDigestTypes, requireKey(key), saltPosition)
            }
        }
    }

    /**
     * HMAC/加盐摘要必须传入密钥或盐值
     */
    private fun requireKey(key: ByteArray?): ByteArray {
        return key ?: throw EncryptException(EncryptExceptionEnums.KEY_REQUIRED)
    }
}
