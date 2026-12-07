package com.sik.sikencrypt.message_digest

import com.sik.sikencrypt.EncryptException
import com.sik.sikencrypt.EncryptExceptionEnums
import com.sik.sikencrypt.MessageDigestTypes
import java.io.InputStream

/**
 * HMAC 信息摘要
 *
 * 支持 [MessageDigestTypes.HMAC_MD5]、[MessageDigestTypes.HMAC_SHA256]、[MessageDigestTypes.HMAC_SM3]
 *
 * @param messageDigestTypes HMAC 摘要类型
 * @param key HMAC 密钥，不能为空
 */
class HmacMessageDigest(
    messageDigestTypes: MessageDigestTypes,
    key: ByteArray,
) : AbstractMessageDigest() {
    private val algorithm = messageDigestTypes.algorithm
    private val key = key.copyOf()

    init {
        if (!messageDigestTypes.isHmac) {
            throw EncryptException(EncryptExceptionEnums.MODE_NOT_SUPPORT)
        }
        if (this.key.isEmpty()) {
            throw EncryptException(EncryptExceptionEnums.KEY_EMPTY)
        }
    }

    override fun digest(inputStream: InputStream): ByteArray {
        return pump(HmacDigestEngine(algorithm, key), inputStream)
    }
}
