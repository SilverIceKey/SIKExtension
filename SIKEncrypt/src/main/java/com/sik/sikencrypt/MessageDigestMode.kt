package com.sik.sikencrypt

/**
 * 信息摘要形态
 */
enum class MessageDigestMode {
    /**
     * 普通摘要，不需要密钥或盐值
     */
    PLAIN,

    /**
     * HMAC 摘要，需要传入密钥
     */
    HMAC,

    /**
     * 加盐摘要，需要传入盐值
     */
    SALTED,
}
