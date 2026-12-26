package com.flowtechai.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.flowtechai.app.data.db.AppDatabase
import com.flowtechai.app.domain.InvoicePayload
import com.flowtechai.app.ui.components.InvoicePreviewDialog
import com.flowtechai.app.ui.dashboard.DashboardScreen
import com.flowtechai.app.ui.dashboard.DashboardViewModel
import com.flowtechai.app.ui.gemini.GeminiScreen
import com.flowtechai.app.ui.gemini.GeminiViewModel
import com.flowtechai.app.ui.products.ProductsScreen
import com.flowtechai.app.ui.products.ProductsViewModel
import com.flowtechai.app.ui.settings.SettingsScreen
import com.flowtechai.app.ui.settings.SettingsViewModel
import com.flowtechai.app.ui.theme.AccentBlue
import com.flowtechai.app.ui.theme.AccentPurple
import com.flowtechai.app.ui.theme.BgSurface
import com.flowtechai.app.ui.theme.DangerRose
import com.flowtechai.app.ui.theme.DarkFlowColors
import com.flowtechai.app.ui.theme.FlowBackgroundBrush
import com.flowtechai.app.ui.theme.FlowDivider
import com.flowtechai.app.ui.theme.FlowtechaiTheme
import com.flowtechai.app.ui.theme.GlassBorder
import com.flowtechai.app.ui.theme.LightFlowColors
import com.flowtechai.app.ui.theme.OnAccent
import com.flowtechai.app.ui.theme.SnackbarBg
import com.flowtechai.app.ui.theme.SnackbarBorder
import com.flowtechai.app.ui.theme.SnackbarText
import com.flowtechai.app.ui.theme.SurfaceInset
import com.flowtechai.app.ui.theme.TextPrimary
import com.flowtechai.app.ui.theme.TextSecondary
import com.flowtechai.app.ui.theme.ThemePreferences
import com.flowtechai.app.ui.vpn.VpnScreen
import com.flowtechai.app.ui.vpn.VpnViewModel
import com.flowtechai.app.util.CrashLogger
import com.flowtechai.app.util.DateClock
import kotlinx.coroutines.launch

private data class NavTab(
    val title: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashLogger.install(this)
        val initialDark = ThemePreferences.init(this)
        applySystemBarsForTheme(initialDark)

        val db = (application as FlowtechApp).database
        val pendingCrashLog = CrashLogger.getLastCrashReport(this)

        setContent {
            val isDarkMode by ThemePreferences.isDarkModeFlow.collectAsState()
            var crashReportToShow by remember { mutableStateOf(pendingCrashLog) }

            DisposableEffect(isDarkMode) {
                applySystemBarsForTheme(isDarkMode)
                onDispose {}
            }

            val toggleTheme: () -> Unit = {
                ThemePreferences.toggle(this@MainActivity)
            }

            FlowtechaiTheme(darkTheme = isDarkMode) {
                FlowtechMainShell(
                    db = db,
                    isDarkMode = isDarkMode,
                    onToggleTheme = toggleTheme,
                    crashReport = crashReportToShow,
                    onDismissCrashReport = {
                        CrashLogger.clearLastCrashReport(this@MainActivity)
                        crashReportToShow = null
                    },
                    onCopyCrashReport = { report ->
                        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Flowtechai Crash Report", report))
                    }
                )
            }
        }
    }

    private fun applySystemBarsForTheme(isDark: Boolean) {
        val windowBgArgb = if (isDark) DarkFlowColors.bgDeep.toArgb() else LightFlowColors.bgGradientTop.toArgb()
        window.decorView.setBackgroundColor(windowBgArgb)
        enableEdgeToEdge(
            statusBarStyle = if (isDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            },
            navigationBarStyle = if (isDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            }
        )
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }
    }

    override fun onResume() {
        super.onResume()
        // همگام‌سازی خودکار تاریخ شمسی و محاسبات روزشمار در صورت عبور از نیمه‌شب
        DateClock.refresh()
    }
}

@Composable
private fun FlowtechMainShell(
    db: AppDatabase,
    isDarkMode: Boolean,
    onToggleTheme: () -> Unit,
    crashReport: String?,
    onDismissCrashReport: () -> Unit,
    onCopyCrashReport: (String) -> Unit
) {
    val tabs = listOf(
        NavTab("داشبورد", Icons.Rounded.Dashboard),
        NavTab("جمنای", Icons.Rounded.AutoAwesome),
        NavTab("فیلترشکن", Icons.Rounded.Shield),
        NavTab("محصولات", Icons.Rounded.Inventory2),
        NavTab("تنظیمات", Icons.Rounded.Settings)
    )
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var activeInvoicePayload by remember { mutableStateOf<InvoicePayload?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.showSnackbar(msg)
        }
    }

    val handleInvoiceRequest: (InvoicePayload) -> Unit = { payload ->
        activeInvoicePayload = payload
    }

    val dashboardViewModel: DashboardViewModel = viewModel(
        factory = DashboardViewModel.Factory(db)
    )
    val geminiViewModel: GeminiViewModel = viewModel(
        factory = GeminiViewModel.Factory(db)
    )
    val vpnViewModel: VpnViewModel = viewModel(
        factory = VpnViewModel.Factory(db)
    )
    val productsViewModel: ProductsViewModel = viewModel(
        factory = ProductsViewModel.Factory(db)
    )
    val settingsViewModel: SettingsViewModel = viewModel(
        factory = SettingsViewModel.Factory(db)
    )

    if (!crashReport.isNullOrBlank()) {
        CrashReportDialog(
            report = crashReport,
            onCopy = {
                onCopyCrashReport(crashReport)
                showMessage("گزارش خطا در کلیپ‌بورد کپی شد")
            },
            onDismiss = onDismissCrashReport
        )
    }

    activeInvoicePayload?.let { payload ->
        InvoicePreviewDialog(
            payload = payload,
            onDismiss = { activeInvoicePayload = null },
            onShowMessage = showMessage
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            ) { data ->
                val snackShape = RoundedCornerShape(12.dp)
                Snackbar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = if (isDarkMode) 6.dp else 4.dp,
                            shape = snackShape
                        )
                        .border(1.dp, SnackbarBorder, snackShape),
                    shape = snackShape,
                    containerColor = SnackbarBg,
                    contentColor = SnackbarText,
                    actionContentColor = AccentBlue,
                    dismissActionContentColor = TextSecondary,
                    action = data.visuals.actionLabel?.let { actionLabel ->
                        {
                            TextButton(onClick = { data.performAction() }) {
                                Text(
                                    text = actionLabel,
                                    color = AccentBlue,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                ) {
                    Text(
                        text = data.visuals.message,
                        color = SnackbarText,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 19.sp
                    )
                }
            }
        },
        bottomBar = {
            Column {
                HorizontalDivider(color = FlowDivider)
                NavigationBar(
                    containerColor = BgSurface.copy(alpha = 0.98f),
                    tonalElevation = 0.dp
                ) {
                    tabs.forEachIndexed { index, tab ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(tab.icon, contentDescription = tab.title) },
                            label = { Text(tab.title, fontSize = 11.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = AccentBlue,
                                selectedTextColor = AccentBlue,
                                indicatorColor = AccentPurple.copy(alpha = if (isDarkMode) 0.22f else 0.14f),
                                unselectedIconColor = TextSecondary,
                                unselectedTextColor = TextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FlowBackgroundBrush)
                .padding(innerPadding)
        ) {
            Crossfade(
                targetState = selectedTab,
                animationSpec = tween(durationMillis = 180),
                label = "tab_crossfade"
            ) { tabIndex ->
                when (tabIndex) {
                    0 -> DashboardScreen(
                        viewModel = dashboardViewModel,
                        isDarkMode = isDarkMode,
                        onToggleTheme = onToggleTheme,
                        onShowMessage = showMessage,
                        onNavigateToGemini = { selectedTab = 1 },
                        onNavigateToVpn = { selectedTab = 2 },
                        onNavigateToProducts = { selectedTab = 3 }
                    )

                    1 -> GeminiScreen(
                        viewModel = geminiViewModel,
                        onIssueInvoice = handleInvoiceRequest,
                        onShowMessage = showMessage
                    )

                    2 -> VpnScreen(
                        viewModel = vpnViewModel,
                        onIssueInvoice = handleInvoiceRequest,
                        onShowMessage = showMessage
                    )

                    3 -> ProductsScreen(
                        viewModel = productsViewModel,
                        onIssueInvoice = handleInvoiceRequest,
                        onShowMessage = showMessage
                    )

                    else -> SettingsScreen(
                        viewModel = settingsViewModel,
                        isDarkMode = isDarkMode,
                        onToggleTheme = onToggleTheme,
                        onIssueInvoice = handleInvoiceRequest,
                        onShowMessage = showMessage
                    )
                }
            }
        }
    }
}

@Composable
private fun CrashReportDialog(
    report: String,
    onCopy: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        iconContentColor = DangerRose,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        icon = {
            Icon(
                imageVector = Icons.Rounded.BugReport,
                contentDescription = null,
                tint = DangerRose
            )
        },
        title = {
            Text(
                text = "گزارش خطای اجرای قبلی",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "برنامه در اجرای قبلی دچار خطای غیرمنتظره شد. می‌توانید متن خطا را کپی کرده و برای رفع سریع ارسال کنید:",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 100.dp, max = 260.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceInset)
                            .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                            .verticalScroll(rememberScrollState())
                            .padding(10.dp)
                    ) {
                        Text(
                            text = report,
                            fontSize = 10.sp,
                            lineHeight = 14.sp,
                            fontFamily = FontFamily.Monospace,
                            color = TextPrimary
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCopy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentBlue,
                    contentColor = OnAccent
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("کپی گزارش", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("بستن", color = TextSecondary)
            }
        }
    )
}
