package com.sik.sikencrypt.message_digest

import com.sik.sikencrypt.MessageDigestAlgorithm
import java.io.InputStream

/**
 * SM3信息摘要
 *
 */
class SM3MessageDigest : AbstractMessageDigest() {
    override fun digest(inputStream: InputStream): ByteArray {
        return pump(createPlainEngine(MessageDigestAlgorithm.SM3), inputStream)
    }
}
