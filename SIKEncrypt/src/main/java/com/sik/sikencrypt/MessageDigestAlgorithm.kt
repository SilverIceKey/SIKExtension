package com.sik.sikencrypt

/**
 * 信息摘要底层基础算法
 *
 * @property jdkName JDK 中 [java.security.MessageDigest] 使用的算法名称，SM3 使用 BouncyCastle 实现
 */
enum class MessageDigestAlgorithm(val jdkName: String) {
    /**
     * MD5，仅用于兼容历史协议，不建议用于安全场景
     */
    MD5("MD5"),

    /**
     * SHA-256
     */
    SHA256("SHA-256"),

    /**
     * 国密 SM3
     */
    SM3("SM3"),
}
