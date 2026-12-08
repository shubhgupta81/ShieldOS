package com.shieldos.app

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Optional full-screen caller warning for a high-risk call; it never answers or rejects calls. */
class CallWarningActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val origin = intent.getStringExtra(EXTRA_ORIGIN).orEmpty().ifBlank { "Unknown caller" }
        val risk = intent.getIntExtra(EXTRA_RISK, 70)
        val reason = intent.getStringExtra(EXTRA_REASON).orEmpty()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(
                background = Color(0xFF110605),
                surface = Color(0xFF241313),
                primary = Color(0xFFFF453A),
                onPrimary = Color.White,
                onBackground = Color.White,
                onSurface = Color.White
            )) {
                CallWarningScreen(origin, risk, reason, onDismiss = ::finish)
            }
        }
    }

    companion object {
        private const val EXTRA_ORIGIN = "warning_origin"
        private const val EXTRA_RISK = "warning_risk"
        private const val EXTRA_REASON = "warning_reason"

        fun show(context: Context, origin: String, risk: Int, reason: String) {
            context.startActivity(
                Intent(context, CallWarningActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    putExtra(EXTRA_ORIGIN, origin)
                    putExtra(EXTRA_RISK, risk)
                    putExtra(EXTRA_REASON, reason)
                }
            )
        }
    }
}

@Composable
private fun CallWarningScreen(origin: String, risk: Int, reason: String, onDismiss: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF110605), contentColor = Color.White) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 28.dp, vertical = 36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text("POSSIBLE SCAM CALL", color = Color(0xFFFF6B61), fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(22.dp))
            Text("Pause before answering", fontSize = 34.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(18.dp))
            Text(origin, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text("$risk% risk", color = Color(0xFFFF6B61), fontSize = 28.sp, fontWeight = FontWeight.Bold)
            if (reason.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Text(reason, color = Color(0xFFFFC9C5), fontSize = 16.sp, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "This warning can be wrong. The call still rings normally. Never share an OTP, PIN or screen with a caller.",
                color = Color(0xFFCDC4C3), fontSize = 15.sp, textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(30.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF453A))
            ) {
                Text("Dismiss warning and return to call", modifier = Modifier.padding(vertical = 8.dp), fontSize = 16.sp)
            }
        }
    }
}
