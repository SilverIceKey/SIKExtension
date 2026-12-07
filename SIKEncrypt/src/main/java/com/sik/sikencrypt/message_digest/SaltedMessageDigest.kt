package com.sik.sikencrypt.message_digest

import com.sik.sikencrypt.EncryptException
import com.sik.sikencrypt.EncryptExceptionEnums
import com.sik.sikencrypt.MessageDigestSaltPosition
import com.sik.sikencrypt.MessageDigestTypes
import java.io.InputStream

/**
 * 加盐信息摘要
 *
 * 支持 [MessageDigestTypes.SALTED_MD5]、[MessageDigestTypes.SALTED_SHA256]、[MessageDigestTypes.SALTED_SM3]
 *
 * @param messageDigestTypes 加盐摘要类型
 * @param salt 盐值，不能为空
 * @param saltPosition 盐值拼接位置，默认拼接在数据前面：digest(salt + data)
 */
class SaltedMessageDigest(
    messageDigestTypes: MessageDigestTypes,
    salt: ByteArray,
    private val saltPosition: MessageDigestSaltPosition = MessageDigestSaltPosition.PREFIX,
) : AbstractMessageDigest() {
    private val algorithm = messageDigestTypes.algorithm
    private val salt = salt.copyOf()

    init {
        if (!messageDigestTypes.isSalted) {
            throw EncryptException(EncryptExceptionEnums.MODE_NOT_SUPPORT)
        }
        if (this.salt.isEmpty()) {
            throw EncryptException(EncryptExceptionEnums.KEY_EMPTY)
        }
    }

    override fun digest(inputStream: InputStream): ByteArray {
        return pump(SaltedDigestEngine(algorithm, salt, saltPosition), inputStream)
    }
}
