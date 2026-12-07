package com.sik.sikencrypt.message_digest

import com.sik.sikencrypt.MessageDigestAlgorithm
import java.io.InputStream

/**
 * MD5信息摘要
 *
 */
class MD5MessageDigest : AbstractMessageDigest() {
    override fun digest(inputStream: InputStream): ByteArray {
        return pump(createPlainEngine(MessageDigestAlgorithm.MD5), inputStream)
    }
}
