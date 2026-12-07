package com.sik.sikencrypt

/**
 * 信息摘要类型
 *
 * 每种基础算法（[MessageDigestAlgorithm]）都提供三种形态（[MessageDigestMode]）：
 * - 普通摘要：[MD5]、[SHA256]、[SM3]
 * - HMAC 摘要：[HMAC_MD5]、[HMAC_SHA256]、[HMAC_SM3]，需要传入密钥
 * - 加盐摘要：[SALTED_MD5]、[SALTED_SHA256]、[SALTED_SM3]，需要传入盐值
 *
 * 通过 [MessageDigestUtils.getMode] 获取对应实现。
 *
 * @property algorithm 底层基础算法
 * @property mode 摘要形态
 */
enum class MessageDigestTypes(
    val algorithm: MessageDigestAlgorithm,
    val mode: MessageDigestMode,
) {
    /**
     * MD5 普通摘要
     */
    MD5(MessageDigestAlgorithm.MD5, MessageDigestMode.PLAIN),

    /**
     * SHA-256 普通摘要
     */
    SHA256(MessageDigestAlgorithm.SHA256, MessageDigestMode.PLAIN),

    /**
     * SM3 普通摘要
     */
    SM3(MessageDigestAlgorithm.SM3, MessageDigestMode.PLAIN),

    /**
     * HMAC-MD5 摘要，需要传入密钥
     */
    HMAC_MD5(MessageDigestAlgorithm.MD5, MessageDigestMode.HMAC),

    /**
     * HMAC-SHA256 摘要，需要传入密钥
     */
    HMAC_SHA256(MessageDigestAlgorithm.SHA256, MessageDigestMode.HMAC),

    /**
     * HMAC-SM3 摘要，需要传入密钥
     */
    HMAC_SM3(MessageDigestAlgorithm.SM3, MessageDigestMode.HMAC),

    /**
     * 加盐 MD5 摘要，需要传入盐值
     */
    SALTED_MD5(MessageDigestAlgorithm.MD5, MessageDigestMode.SALTED),

    /**
     * 加盐 SHA-256 摘要，需要传入盐值
     */
    SALTED_SHA256(MessageDigestAlgorithm.SHA256, MessageDigestMode.SALTED),

    /**
     * 加盐 SM3 摘要，需要传入盐值
     */
    SALTED_SM3(MessageDigestAlgorithm.SM3, MessageDigestMode.SALTED),
    ;

    /**
     * 是否普通摘要
     */
    val isPlain: Boolean
        get() = mode == MessageDigestMode.PLAIN

    /**
     * 是否 HMAC 摘要
     */
    val isHmac: Boolean
        get() = mode == MessageDigestMode.HMAC

    /**
     * 是否加盐摘要
     */
    val isSalted: Boolean
        get() = mode == MessageDigestMode.SALTED

    /**
     * 构建该类型是否需要密钥（HMAC）或盐值（加盐）
     */
    val requiresKey: Boolean
        get() = mode != MessageDigestMode.PLAIN
}
