package com.sik.sikencrypt

/**
 * 加盐摘要的盐值拼接位置
 */
enum class MessageDigestSaltPosition {
    /**
     * 盐值在前：digest(salt + data)
     */
    PREFIX,

    /**
     * 盐值在后：digest(data + salt)
     */
    SUFFIX,
}
