package com.flowtechai.app

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.flowtechai.app.ui.theme.FlowBackgroundBrush
import com.flowtechai.app.ui.theme.FlowDivider
import com.flowtechai.app.ui.theme.FlowtechaiTheme
import com.flowtechai.app.ui.theme.TextSecondary
import com.flowtechai.app.ui.theme.ThemePreferences
import com.flowtechai.app.ui.vpn.VpnScreen
import com.flowtechai.app.ui.vpn.VpnViewModel
import com.flowtechai.app.util.DateClock
import kotlinx.coroutines.launch

private data class NavTab(
    val title: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val initialDark = ThemePreferences.isDarkMode(this)
        window.decorView.setBackgroundColor(
            if (initialDark) AndroidColor.parseColor("#070B19") else AndroidColor.parseColor("#F8FAFC")
        )
        enableEdgeToEdge(
            statusBarStyle = if (initialDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            },
            navigationBarStyle = if (initialDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            }
        )

        val db = (application as FlowtechApp).database

        setContent {
            var isDarkMode by remember { mutableStateOf(initialDark) }

            SideEffect {
                window.decorView.setBackgroundColor(
                    if (isDarkMode) AndroidColor.parseColor("#070B19") else AndroidColor.parseColor("#F8FAFC")
                )
                enableEdgeToEdge(
                    statusBarStyle = if (isDarkMode) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (isDarkMode) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                )
            }

            val toggleTheme: () -> Unit = {
                val next = !isDarkMode
                isDarkMode = next
                ThemePreferences.setDarkMode(this@MainActivity, next)
            }

            FlowtechaiTheme(darkTheme = isDarkMode) {
                FlowtechMainShell(
                    db = db,
                    isDarkMode = isDarkMode,
                    onToggleTheme = toggleTheme
                )
            }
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
    onToggleTheme: () -> Unit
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

    activeInvoicePayload?.let { payload ->
        InvoicePreviewDialog(
            payload = payload,
            onDismiss = { activeInvoicePayload = null },
            onShowMessage = showMessage
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            Column {
                HorizontalDivider(color = FlowDivider)
                NavigationBar(
                    containerColor = BgSurface.copy(alpha = 0.96f),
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
