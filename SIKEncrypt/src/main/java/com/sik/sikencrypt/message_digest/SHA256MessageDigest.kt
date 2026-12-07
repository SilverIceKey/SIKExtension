package com.sik.sikencrypt.message_digest

import com.sik.sikencrypt.MessageDigestAlgorithm
import java.io.InputStream

/**
 * SHA256信息摘要
 *
 */
class SHA256MessageDigest : AbstractMessageDigest() {
    override fun digest(inputStream: InputStream): ByteArray {
        return pump(createPlainEngine(MessageDigestAlgorithm.SHA256), inputStream)
    }
}
