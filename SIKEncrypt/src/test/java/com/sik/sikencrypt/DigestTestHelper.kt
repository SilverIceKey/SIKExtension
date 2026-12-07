package com.sik.sikencrypt

import org.junit.Assert.assertEquals
import java.io.File

/**
 * 将内容写入临时文件，并校验文件摘要与字节摘要一致
 */
internal fun assertFileDigestEquals(digest: IMessageDigest, content: ByteArray) {
    val file = File.createTempFile("sikencrypt-digest", ".tmp")
    try {
        file.writeBytes(content)
        // 默认输出类型为十六进制
        assertEquals(digest.digestToHex(content), digest.digestFile(file.absolutePath))
        assertEquals(
            digest.digestToHex(content),
            digest.digestFile(file.absolutePath, MessageDigestFileOutType.HEX)
        )
    } finally {
        file.delete()
    }
}

/**
 * 临时文件内容
 */
internal val TEST_DATA: ByteArray = "hello SIKEncrypt".toByteArray()

/**
 * 临时文件使用的密钥或盐值
 */
internal val TEST_KEY: ByteArray = "0123456789abcdef".toByteArray()
