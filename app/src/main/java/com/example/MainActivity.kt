package com.example

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PointOfSale
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PointOfSale
import androidx.compose.material.icons.outlined.TableChart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ProductEntity
import com.example.data.local.TransactionWithItems
import com.example.data.preferences.AppDarkMode
import com.example.data.spreadsheet.SheetTab
import com.example.ui.AppDestination
import com.example.ui.KasirViewModel
import com.example.ui.UiEvent
import com.example.ui.components.ImportPreviewDialog
import com.example.ui.components.ProductEditorSheet
import com.example.ui.components.ReceiptDialog
import com.example.ui.components.ThemeAndOfflineDialog
import com.example.ui.screens.CashierScreen
import com.example.ui.screens.InventoryScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.screens.SpreadsheetScreen
import com.example.ui.theme.KasirSheetTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.decorView.isForceDarkAllowed = false
        }
        enableEdgeToEdge()
        setContent {
            KasirSheetApp()
        }
    }
}

private data class NavItemSpec(
    val destination: AppDestination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KasirSheetApp() {
    val context = LocalContext.current
    val viewModel: KasirViewModel = viewModel(factory = KasirViewModel.provideFactory(context))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentDestination by remember { mutableStateOf(AppDestination.POS) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showProductEditor by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var inspectedReceipt by remember { mutableStateOf<TransactionWithItems?>(null) }
    var pendingCsvTab by remember { mutableStateOf(SheetTab.PRODUCTS) }

    val isCurrentlyDark = when (uiState.settings.darkMode) {
        AppDarkMode.LIGHT -> false
        AppDarkMode.DARK -> true
        AppDarkMode.SYSTEM -> isSystemInDarkTheme()
    }

    val activity = remember(context) { context.findComponentActivity() }
    DisposableEffect(activity, isCurrentlyDark) {
        activity?.enableEdgeToEdge(
            statusBarStyle = if (isCurrentlyDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            },
            navigationBarStyle = if (isCurrentlyDark) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            }
        )
        onDispose {}
    }

    val exportXlsxLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri: Uri? ->
        if (uri != null) viewModel.exportXlsxToUri(uri)
    }

    val exportCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) viewModel.exportCsvToUri(uri, pendingCsvTab)
    }

    val importSheetLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val displayName = resolveDisplayName(context, uri)
            viewModel.inspectImportUri(uri, displayName)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is UiEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
                is UiEvent.ShareFile -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = event.mimeType
                        putExtra(Intent.EXTRA_STREAM, event.uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, event.title))
                }
                is UiEvent.ShareReceiptText -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, event.text)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Bagikan Struk"))
                }
            }
        }
    }

    if (currentDestination != AppDestination.POS) {
        BackHandler {
            currentDestination = AppDestination.POS
        }
    }

    val navItems = listOf(
        NavItemSpec(AppDestination.POS, stringResource(R.string.nav_pos), Icons.Rounded.PointOfSale, Icons.Outlined.PointOfSale, "nav_pos"),
        NavItemSpec(AppDestination.INVENTORY, stringResource(R.string.nav_inventory), Icons.Rounded.Inventory2, Icons.Outlined.Inventory2, "nav_inventory"),
        NavItemSpec(AppDestination.SHEET, stringResource(R.string.nav_sheet), Icons.Rounded.TableChart, Icons.Outlined.TableChart, "nav_sheet"),
        NavItemSpec(AppDestination.REPORT, stringResource(R.string.nav_report), Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_report")
    )

    val launchImportPicker = {
        importSheetLauncher.launch(
            arrayOf(
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                "text/csv",
                "text/comma-separated-values",
                "text/plain",
                "application/vnd.ms-excel",
                "*/*"
            )
        )
    }

    val launchExportXlsx = {
        val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        exportXlsxLauncher.launch("KasirSheet_$stamp.xlsx")
    }

    val launchExportCsv = { tab: SheetTab ->
        pendingCsvTab = tab
        val stamp = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
        exportCsvLauncher.launch("KasirSheet_${tab.name.lowercase(Locale.US)}_$stamp.csv")
    }

    KasirSheetTheme(
        themePreset = uiState.settings.themePreset,
        darkMode = uiState.settings.darkMode
    ) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 760.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    shadowElevation = 1.dp
                ) {
                    Column {
                        TopAppBar(
                            title = {
                                Column {
                                    Text(
                                        text = uiState.settings.storeName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = when (currentDestination) {
                                            AppDestination.POS -> "Kasir Ramah • ${uiState.products.size} Barang"
                                            AppDestination.INVENTORY -> "Pencatatan & Stok Barang"
                                            AppDestination.SHEET -> "Tampilan Spreadsheet & Excel"
                                            AppDestination.REPORT -> "Ringkasan, Tema & Log"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            actions = {
                                Surface(
                                    onClick = { showThemeDialog = true },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (uiState.isEffectiveOffline) {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    },
                                    modifier = Modifier.testTag("offline_status_pill")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (uiState.isEffectiveOffline) Icons.Rounded.CloudOff else Icons.Rounded.Wifi,
                                            contentDescription = null,
                                            tint = if (uiState.isEffectiveOffline) {
                                                MaterialTheme.colorScheme.onTertiaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            },
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (uiState.isEffectiveOffline) "Offline" else "Online",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (uiState.isEffectiveOffline) {
                                                MaterialTheme.colorScheme.onTertiaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.onPrimaryContainer
                                            }
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { viewModel.toggleLightDark(isCurrentlyDark) },
                                    modifier = Modifier.testTag("quick_dark_mode_toggle")
                                ) {
                                    Icon(
                                        imageVector = if (isCurrentlyDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                        contentDescription = "Ganti mode terang atau gelap"
                                    )
                                }
                                IconButton(
                                    onClick = { showThemeDialog = true },
                                    modifier = Modifier.testTag("open_theme_dialog_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = "Pilih 2 tema dan pengaturan offline"
                                    )
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                                navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                                titleContentColor = MaterialTheme.colorScheme.onSurface,
                                actionIconContentColor = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        if (uiState.isBusy) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ) {
                        val navBarItemColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        navItems.forEach { item ->
                            val selected = currentDestination == item.destination
                            val badgeCount = when (item.destination) {
                                AppDestination.POS -> uiState.cartTotalItems
                                AppDestination.INVENTORY -> uiState.lowStockProducts.size
                                else -> 0
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentDestination = item.destination },
                                icon = {
                                    NavIconWithBadge(
                                        icon = if (selected) item.selectedIcon else item.unselectedIcon,
                                        label = item.label,
                                        badgeCount = badgeCount,
                                        isAlert = item.destination == AppDestination.INVENTORY
                                    )
                                },
                                label = { Text(item.label, maxLines = 1) },
                                colors = navBarItemColors,
                                modifier = Modifier.testTag(item.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        val navRailItemColors = NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            navItems.forEach { item ->
                                val selected = currentDestination == item.destination
                                val badgeCount = when (item.destination) {
                                    AppDestination.POS -> uiState.cartTotalItems
                                    AppDestination.INVENTORY -> uiState.lowStockProducts.size
                                    else -> 0
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentDestination = item.destination },
                                    icon = {
                                        NavIconWithBadge(
                                            icon = if (selected) item.selectedIcon else item.unselectedIcon,
                                            label = item.label,
                                            badgeCount = badgeCount,
                                            isAlert = item.destination == AppDestination.INVENTORY
                                        )
                                    },
                                    label = { Text(item.label, maxLines = 1) },
                                    colors = navRailItemColors,
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentDestination) {
                        AppDestination.POS -> CashierScreen(
                            uiState = uiState,
                            onAddToCart = viewModel::addToCart,
                            onUpdateCartQty = viewModel::updateCartQuantity,
                            onClearCart = viewModel::clearCart,
                            onCheckout = viewModel::checkout,
                            onOpenAddProduct = {
                                editingProduct = null
                                showProductEditor = true
                            },
                            onOpenImportSheet = launchImportPicker,
                            onLoadTemplate = viewModel::loadStarterTemplate
                        )

                        AppDestination.INVENTORY -> InventoryScreen(
                            uiState = uiState,
                            onAddProduct = {
                                editingProduct = null
                                showProductEditor = true
                            },
                            onEditProduct = { product ->
                                editingProduct = product
                                showProductEditor = true
                            },
                            onAdjustStock = viewModel::adjustStock,
                            onDeleteProduct = viewModel::deleteProduct,
                            onImportSheet = launchImportPicker,
                            onLoadTemplate = viewModel::loadStarterTemplate
                        )

                        AppDestination.SHEET -> SpreadsheetScreen(
                            uiState = uiState,
                            onExportXlsx = launchExportXlsx,
                            onExportCsv = launchExportCsv,
                            onShareXlsx = viewModel::shareWorkbookXlsx,
                            onImportFile = launchImportPicker,
                            onSyncGoogleSheet = viewModel::syncGoogleSheetUrl,
                            onEditProduct = { product ->
                                editingProduct = product
                                showProductEditor = true
                            },
                            onViewReceipt = { tx -> inspectedReceipt = tx }
                        )

                        AppDestination.REPORT -> ReportScreen(
                            uiState = uiState,
                            onUpdateStoreProfile = viewModel::updateStoreProfile,
                            onSelectThemePreset = viewModel::setThemePreset,
                            onSelectDarkMode = viewModel::setDarkMode,
                            onToggleOfflineOnly = viewModel::setOfflineOnly,
                            onViewReceipt = { tx -> inspectedReceipt = tx },
                            onGoToInventory = { currentDestination = AppDestination.INVENTORY }
                        )
                    }
                }
            }
        }
    }

    if (showProductEditor) {
        ProductEditorSheet(
            initialProduct = editingProduct,
            suggestedSku = viewModel.generateNextSku(),
            existingCategories = uiState.categories,
            onDismiss = { showProductEditor = false },
            onSave = { product ->
                viewModel.saveProduct(product) {
                    showProductEditor = false
                }
            }
        )
    }

    if (showThemeDialog) {
        ThemeAndOfflineDialog(
            currentPreset = uiState.settings.themePreset,
            currentDarkMode = uiState.settings.darkMode,
            offlineOnly = uiState.settings.offlineOnly,
            isDeviceOnline = uiState.isDeviceOnline,
            onSelectPreset = viewModel::setThemePreset,
            onSelectDarkMode = viewModel::setDarkMode,
            onToggleOfflineOnly = viewModel::setOfflineOnly,
            onDismiss = { showThemeDialog = false }
        )
    }

    val activeReceipt = uiState.latestReceipt ?: inspectedReceipt
    if (activeReceipt != null) {
        ReceiptDialog(
            transaction = activeReceipt,
            storeName = uiState.settings.storeName,
            onShare = { viewModel.shareReceiptText(activeReceipt) },
            onDismiss = {
                viewModel.dismissLatestReceipt()
                inspectedReceipt = null
            }
        )
    }

    uiState.importPreview?.let { preview ->
        ImportPreviewDialog(
            preview = preview,
            onConfirm = { replaceAll -> viewModel.confirmImport(replaceAll) },
            onDismiss = viewModel::dismissImportPreview
        )
    }
    }
}

@Composable
private fun NavIconWithBadge(
    icon: ImageVector,
    label: String,
    badgeCount: Int,
    isAlert: Boolean
) {
    if (badgeCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = if (isAlert) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    contentColor = if (isAlert) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimary
                ) {
                    Text(badgeCount.toString())
                }
            }
        ) {
            Icon(icon, contentDescription = label)
        }
    } else {
        Icon(icon, contentDescription = label)
    }
}

private fun resolveDisplayName(context: android.content.Context, uri: Uri): String {
    var name = "Spreadsheet"
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst()) {
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0) {
                name = cursor.getString(idx) ?: name
            }
        }
    }
    return name
}

private tailrec fun Context.findComponentActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findComponentActivity()
    else -> null
}
