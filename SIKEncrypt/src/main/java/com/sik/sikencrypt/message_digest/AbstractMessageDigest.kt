package com.sik.sikencrypt.message_digest

import com.sik.sikcore.data.ConvertUtils
import com.sik.sikencrypt.EncryptException
import com.sik.sikencrypt.EncryptExceptionEnums
import com.sik.sikencrypt.IMessageDigest
import com.sik.sikencrypt.MessageDigestFileOutType
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream

/**
 * 信息摘要抽象基类
 *
 * 统一实现十六进制、Base64 以及文件摘要等通用逻辑，
 * 子类只需要实现 [digest] 的输入流版本即可。
 */
abstract class AbstractMessageDigest : IMessageDigest {

    /**
     * 计算输入流的信息摘要
     */
    protected abstract fun digest(inputStream: InputStream): ByteArray

    override fun digestToHex(dataBytes: ByteArray): String {
        return ConvertUtils.bytesToHex(digest(ByteArrayInputStream(dataBytes)))
    }

    override fun digestToBase64(dataBytes: ByteArray): String {
        return ConvertUtils.bytesToBase64String(digest(ByteArrayInputStream(dataBytes)))
    }

    override fun digest(dataBytes: ByteArray): ByteArray {
        return digest(ByteArrayInputStream(dataBytes))
    }

    override fun digestFile(srcFile: String, outType: MessageDigestFileOutType): String {
        val tempSrcFile = File(srcFile)
        if (!tempSrcFile.exists()) {
            throw EncryptException(EncryptExceptionEnums.FILE_NOT_FOUND)
        } else {
            return tempSrcFile.inputStream().use { fis ->
                when (outType) {
                    MessageDigestFileOutType.HEX -> {
                        ConvertUtils.bytesToHex(digest(fis))
                    }

                    MessageDigestFileOutType.BASE64 -> {
                        ConvertUtils.bytesToBase64String(digest(fis))
                    }
                }
            }
        }
    }
}
