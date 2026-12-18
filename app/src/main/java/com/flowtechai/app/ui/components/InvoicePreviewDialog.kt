package com.flowtechai.app.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.flowtechai.app.domain.InvoicePayload
import com.flowtechai.app.ui.theme.AccentBlue
import com.flowtechai.app.ui.theme.AccentPurple
import com.flowtechai.app.ui.theme.BgDeep
import com.flowtechai.app.ui.theme.BgSurface
import com.flowtechai.app.ui.theme.GlassBorderBright
import com.flowtechai.app.ui.theme.OnAccent
import com.flowtechai.app.ui.theme.ProfitGreen
import com.flowtechai.app.ui.theme.TextPrimary
import com.flowtechai.app.ui.theme.TextSecondary
import com.flowtechai.app.util.InvoiceImageGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * دیالوگ تمام‌عرض پیش‌نمایش فاکتور گرافیکی @flowtechai
 * شامل اشتراک‌گذاری مستقیم در تلگرام، ذخیره در گالری و کپی متن فاکتور
 */
@Composable
fun InvoicePreviewDialog(
    payload: InvoicePayload,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var renderedBitmap by remember(payload) { mutableStateOf<Bitmap?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    LaunchedEffect(payload) {
        renderedBitmap = withContext(Dispatchers.Default) {
            InvoiceImageGenerator.renderInvoiceBitmap(payload)
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .clip(RoundedCornerShape(26.dp))
                .background(BgSurface)
                .border(1.dp, GlassBorderBright, RoundedCornerShape(26.dp))
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // سربرگ دیالوگ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "پیش‌نمایش فاکتور گرافیکی",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "شماره فاکتور: ${payload.invoiceCode} • @flowtechai",
                        fontSize = 11.sp,
                        color = AccentBlue
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "بستن", tint = TextSecondary)
                }
            }

            // تصویر رندر شده فاکتور
            val bmp = renderedBitmap
            if (bmp == null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(0.71f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(BgDeep),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AccentBlue)
                }
            } else {
                val ratio = bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "فاکتور @flowtechai",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, AccentPurple.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                )
            }

            // دکمه اصلی اشتراک‌گذاری مستقیم برای مشتری
            Button(
                enabled = bmp != null && !isBusy,
                onClick = {
                    val current = bmp ?: return@Button
                    isBusy = true
                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            InvoiceImageGenerator.shareInvoiceImage(context, current, payload)
                        }
                        isBusy = false
                        result.onFailure {
                            onShowMessage("خطا در اشتراک‌گذاری فاکتور: ${it.localizedMessage ?: ""}")
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentBlue,
                    contentColor = OnAccent
                ),
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("اشتراک‌گذاری مستقیم فاکتور (تلگرام / واتساپ)", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }

            // دکمه‌های ذخیره در گالری و کپی متن فاکتور
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    enabled = bmp != null && !isBusy,
                    onClick = {
                        val current = bmp ?: return@Button
                        isBusy = true
                        scope.launch {
                            val res = withContext(Dispatchers.IO) {
                                InvoiceImageGenerator.saveInvoiceToGallery(context, current, payload)
                            }
                            isBusy = false
                            res.onSuccess { msg -> onShowMessage(msg) }
                                .onFailure { err -> onShowMessage("خطا در ذخیره: ${err.localizedMessage ?: ""}") }
                        }
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfitGreen.copy(alpha = 0.18f),
                        contentColor = ProfitGreen
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ذخیره در گالری", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        InvoiceImageGenerator.copyInvoiceTextToClipboard(context, payload)
                        onShowMessage("متن فاکتور با آیدی @flowtechai و @flowtechaibot کپی شد")
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentPurple.copy(alpha = 0.2f),
                        contentColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("کپی متن فاکتور", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
