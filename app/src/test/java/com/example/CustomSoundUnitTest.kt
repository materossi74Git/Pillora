package com.example

import android.net.Uri
import com.example.notification.CustomSoundManager
import com.example.notification.NotificationHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CustomSoundUnitTest {

    @Test
    fun `encode and parse custom sound uri preserves label with special chars`() {
        val uri = Uri.parse("content://com.android.externalstorage.documents/document/primary%3AMusic%2Fmio%7Csuono.mp3")
        val encoded = CustomSoundManager.encodeCustomTone(uri, "Mio | Suono Dolce")

        assertTrue(CustomSoundManager.isCustomTone(encoded))
        val parsed = CustomSoundManager.parseCustomTone(encoded)
        assertNotNull(parsed)
        assertEquals(uri.toString(), parsed!!.first.toString())
        assertEquals("Mio | Suono Dolce", parsed.second)
        assertEquals("Mio | Suono Dolce", CustomSoundManager.getDisplayLabel(encoded))
    }

    @Test
    fun `built in sound tones are not treated as custom uris`() {
        assertFalse(CustomSoundManager.isCustomTone(NotificationHelper.SOUND_PILL_SHAKE))
        assertNull(CustomSoundManager.parseCustomTone(NotificationHelper.SOUND_DEFAULT))
        assertEquals("Pastiglie scosse", CustomSoundManager.getDisplayLabel(NotificationHelper.SOUND_PILL_SHAKE))
    }

    @Test
    fun `custom sound generates distinct notification channel id`() {
        val tone1 = CustomSoundManager.encodeCustomTone(Uri.parse("content://media/internal/audio/media/10"), "Campanello")
        val tone2 = CustomSoundManager.encodeCustomTone(Uri.parse("content://media/internal/audio/media/11"), "Melodia")

        val channel1 = NotificationHelper.getChannelId(soundEnabled = true, soundTone = tone1)
        val channel2 = NotificationHelper.getChannelId(soundEnabled = true, soundTone = tone2)
        val silent = NotificationHelper.getChannelId(soundEnabled = false, soundTone = tone1)

        assertTrue(channel1.startsWith("med_channel_custom_"))
        assertTrue(channel1 != channel2)
        assertEquals(NotificationHelper.CHANNEL_SILENT, silent)
    }
}
