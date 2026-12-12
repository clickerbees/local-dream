package io.github.xororz.localdream

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy

internal val LocalPrivacy = staticCompositionLocalOf<MutableState<Boolean>> {
    error("Missing privacy state")
}

@Composable
internal fun PrivacyCover(reveal: () -> Unit) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            securePolicy = SecureFlagPolicy.SecureOn,
        ),
    ) {
        // Older Android releases ignore Compose blur, so cover them entirely.
        val shade = if (Build.VERSION.SDK_INT >= 31) Color(0xED08090C) else Color(0xFF08090C)
        Box(
            Modifier.fillMaxSize().background(shade).pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { reveal() })
            },
        )
    }
}
