package com.sik.sikencrypt

import com.sik.sikencrypt.message_digest.HmacMessageDigest
import com.sik.sikencrypt.message_digest.MD5MessageDigest
import com.sik.sikencrypt.message_digest.SM3MessageDigest
import com.sik.sikencrypt.message_digest.SaltedMessageDigest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Base64 输出依赖 android.util.Base64，需要在 Robolectric 环境下运行
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28], manifest = Config.NONE)
class MessageDigestBase64Test {

    @Test
    fun testPlainDigestToBase64() {
        assertEquals("kAFQmDzST7DWlj99KOF/cg==", MD5MessageDigest().digestToBase64("abc".toByteArray()))
        assertEquals(
            "Zsfw9GLu7dnR8tRr3BDk4kFnxIdc8veiKX2gK49LqOA=",
            SM3MessageDigest().digestToBase64("abc".toByteArray())
        )
    }

    @Test
    fun testHmacDigestToBase64() {
        assertEquals(
            "Ofo/j4vSwDY0FHxWMNJsDHgG0nQjaUTXm+lm6pupFmU=",
            HmacMessageDigest(MessageDigestTypes.HMAC_SM3, TEST_KEY).digestToBase64(TEST_DATA)
        )
    }

    @Test
    fun testSaltedDigestToBase64() {
        assertEquals(
            "87bDQY8AG/UIBB3yKjPjX4tgSeuOKcE89ZEmke7my+g=",
            SaltedMessageDigest(
                MessageDigestTypes.SALTED_SM3,
                TEST_KEY,
                MessageDigestSaltPosition.PREFIX
            ).digestToBase64(TEST_DATA)
        )
    }
}
