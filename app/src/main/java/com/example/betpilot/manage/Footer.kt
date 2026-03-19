package com.example.betpilot.manage

import android.graphics.Color as AColor
import android.widget.TextClock
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.betpilot.BuildConfig
import com.example.betpilot.R

@Composable
fun Footer() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        AndroidView(
            factory = { context ->
                TextClock(context).apply {
                    format24Hour = "HH:mm:ss"
                    setTextColor(AColor.WHITE)
                    textSize = 7f
                }
            }
        )
        Text(
            text = stringResource(R.string.app_name),
            color = Color.White,
            fontSize = 7.sp
        )
        Text(
            text = "${BuildConfig.VERSION_NAME} (${BuildConfig.GIT_HASH})",
            color = Color.White,
            fontSize = 7.sp
        )
    }
}