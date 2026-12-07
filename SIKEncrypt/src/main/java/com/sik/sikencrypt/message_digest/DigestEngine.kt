package com.sik.sikencrypt.message_digest

import com.sik.sikencrypt.MessageDigestAlgorithm
import com.sik.sikencrypt.MessageDigestSaltPosition
import org.bouncycastle.crypto.Digest
import org.bouncycastle.crypto.digests.MD5Digest
import org.bouncycastle.crypto.digests.SHA256Digest
import org.bouncycastle.crypto.digests.SM3Digest
import org.bouncycastle.crypto.macs.HMac
import org.bouncycastle.crypto.params.KeyParameter
import java.io.InputStream
import java.security.MessageDigest

/**
 * 摘要计算引擎，用于屏蔽 JDK 与 BouncyCastle 摘要实现之间的差异
 */
internal interface DigestEngine {
    /**
     * 更新数据
     */
    fun update(buffer: ByteArray, offset: Int, length: Int)

    /**
     * 结束计算并返回摘要结果
     */
    fun doFinal(): ByteArray
}

/**
 * 基于 JDK [MessageDigest] 的普通摘要引擎
 */
internal class JdkDigestEngine(algorithm: String) : DigestEngine {
    private val messageDigest = MessageDigest.getInstance(algorithm)

    override fun update(buffer: ByteArray, offset: Int, length: Int) {
        messageDigest.update(buffer, offset, length)
    }

    override fun doFinal(): ByteArray {
        return messageDigest.digest()
    }
}

/**
 * 基于 BouncyCastle [Digest] 的普通摘要引擎
 */
internal class BcDigestEngine(private val digest: Digest) : DigestEngine {
    override fun update(buffer: ByteArray, offset: Int, length: Int) {
        digest.update(buffer, offset, length)
    }

    override fun doFinal(): ByteArray {
        return ByteArray(digest.digestSize).also { digest.doFinal(it, 0) }
    }
}

/**
 * HMAC 摘要引擎
 */
internal class HmacDigestEngine(algorithm: MessageDigestAlgorithm, key: ByteArray) : DigestEngine {
    private val hMac = HMac(bcDigest(algorithm)).apply { init(KeyParameter(key)) }

    override fun update(buffer: ByteArray, offset: Int, length: Int) {
        hMac.update(buffer, offset, length)
    }

    override fun doFinal(): ByteArray {
        return ByteArray(hMac.macSize).also { hMac.doFinal(it, 0) }
    }
}

/**
 * 加盐摘要引擎
 */
internal class SaltedDigestEngine(
    algorithm: MessageDigestAlgorithm,
    salt: ByteArray,
    private val saltPosition: MessageDigestSaltPosition,
) : DigestEngine {
    private val digest = bcDigest(algorithm)
    private val salt = salt.copyOf()

    init {
        if (saltPosition == MessageDigestSaltPosition.PREFIX) {
            digest.update(salt, 0, salt.size)
        }
    }

    override fun update(buffer: ByteArray, offset: Int, length: Int) {
        digest.update(buffer, offset, length)
    }

    override fun doFinal(): ByteArray {
        if (saltPosition == MessageDigestSaltPosition.SUFFIX) {
            digest.update(salt, 0, salt.size)
        }
        return ByteArray(digest.digestSize).also { digest.doFinal(it, 0) }
    }
}

/**
 * 创建普通摘要引擎，SM3 使用 BouncyCastle 实现，其余使用 JDK 实现
 */
internal fun createPlainEngine(algorithm: MessageDigestAlgorithm): DigestEngine {
    return when (algorithm) {
        MessageDigestAlgorithm.MD5 -> JdkDigestEngine(algorithm.jdkName)
        MessageDigestAlgorithm.SHA256 -> JdkDigestEngine(algorithm.jdkName)
        MessageDigestAlgorithm.SM3 -> BcDigestEngine(SM3Digest())
    }
}

/**
 * 创建 BouncyCastle 摘要实现，用于 HMAC 与加盐摘要
 */
private fun bcDigest(algorithm: MessageDigestAlgorithm): Digest {
    return when (algorithm) {
        MessageDigestAlgorithm.MD5 -> MD5Digest()
        MessageDigestAlgorithm.SHA256 -> SHA256Digest()
        MessageDigestAlgorithm.SM3 -> SM3Digest()
    }
}

/**
 * 将输入流中的数据全部写入摘要引擎并返回结果
 */
internal fun pump(engine: DigestEngine, inputStream: InputStream): ByteArray {
    val buffer = ByteArray(1024)
    var bytesRead: Int
    while (inputStream.read(buffer).also { bytesRead = it } != -1) {
        engine.update(buffer, 0, bytesRead)
    }
    return engine.doFinal()
}
