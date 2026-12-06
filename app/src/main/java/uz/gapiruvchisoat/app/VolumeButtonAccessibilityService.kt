package uz.gapiruvchisoat.app

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

class VolumeButtonAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var longPressTriggered = false
    private val longPressDelayMs = 550L

    private val longPressRunnable = Runnable {
        longPressTriggered = true
        ClockSpeaker.speakCurrentTime(
            context = this,
            withVibration = true,
            introSound = IntroSound.GUITAR
        )
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (!PrefsManager.isVolumeButtonEnabled(this)) {
            return super.onKeyEvent(event)
        }

        if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP) {
            when (event.action) {
                KeyEvent.ACTION_DOWN -> {
                    if (event.repeatCount == 0) {
                        longPressTriggered = false
                        handler.removeCallbacks(longPressRunnable)
                        handler.postDelayed(longPressRunnable, longPressDelayMs)
                    }
                    return false
                }
                KeyEvent.ACTION_UP -> {
                    handler.removeCallbacks(longPressRunnable)
                    if (longPressTriggered) {
                        longPressTriggered = false
                        return true
                    }
                }
            }
        }
        return super.onKeyEvent(event)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Key events only
    }

    override fun onInterrupt() {
        handler.removeCallbacks(longPressRunnable)
    }
}
