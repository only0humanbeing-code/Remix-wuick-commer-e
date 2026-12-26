package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HomeRepairService
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.LocalLaundryService
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.QuickGreenDark

enum class ServiceHubVertical(
    val id: String,
    val brandSuffix: String,
    val title: String,
    val shortPillLabel: String,
    val accentColor: Color,
    val softHeaderColor: Color,
    val softHeaderDarkColor: Color,
    val icon: ImageVector,
    val testTagSuffix: String
) {
    B2B(
        id = "b2b",
        brandSuffix = "b2b",
        title = "Wholesale B2B",
        shortPillLabel = "B2B",
        accentColor = Color(0xFF1D4ED8),
        softHeaderColor = Color(0xFFDBEAFE),
        softHeaderDarkColor = Color(0xFF172554),
        icon = Icons.Rounded.BusinessCenter,
        testTagSuffix = "b2b"
    ),
    EAT_CAFE(
        id = "eat_cafe",
        brandSuffix = "eat",
        title = "Eat & Café",
        shortPillLabel = "Eat",
        accentColor = Color(0xFFEA580C),
        softHeaderColor = Color(0xFFFFEDD5),
        softHeaderDarkColor = Color(0xFF431407),
        icon = Icons.Rounded.Restaurant,
        testTagSuffix = "eat_cafe"
    ),
    PRINT(
        id = "print",
        brandSuffix = "print",
        title = "Print",
        shortPillLabel = "Print",
        accentColor = Color(0xFF7C3AED),
        softHeaderColor = Color(0xFFEDE9FE),
        softHeaderDarkColor = Color(0xFF2E1065),
        icon = Icons.Rounded.Print,
        testTagSuffix = "print"
    ),
    MANPOWER(
        id = "manpower",
        brandSuffix = "workforce",
        title = "Manpower Hiring",
        shortPillLabel = "Staff",
        accentColor = Color(0xFF334155),
        softHeaderColor = Color(0xFFE2E8F0),
        softHeaderDarkColor = Color(0xFF1E293B),
        icon = Icons.Rounded.Engineering,
        testTagSuffix = "manpower"
    ),
    FASHION(
        id = "fashion",
        brandSuffix = "fashion",
        title = "Fashion",
        shortPillLabel = "Fashion",
        accentColor = Color(0xFFBE185D),
        softHeaderColor = Color(0xFFFCE7F3),
        softHeaderDarkColor = Color(0xFF500724),
        icon = Icons.Rounded.Checkroom,
        testTagSuffix = "fashion"
    ),
    HOME_SERVICES(
        id = "home_services",
        brandSuffix = "services",
        title = "Home Services",
        shortPillLabel = "Services",
        accentColor = Color(0xFF0F766E),
        softHeaderColor = Color(0xFFCCFBF1),
        softHeaderDarkColor = Color(0xFF134E4A),
        icon = Icons.Rounded.HomeRepairService,
        testTagSuffix = "home_services"
    ),
    LAUNDRY(
        id = "laundry",
        brandSuffix = "laundry",
        title = "Laundry",
        shortPillLabel = "Laundry",
        accentColor = Color(0xFF0284C7),
        softHeaderColor = Color(0xFFE0F2FE),
        softHeaderDarkColor = Color(0xFF0C4A6E),
        icon = Icons.Rounded.LocalLaundryService,
        testTagSuffix = "laundry"
    ),
    RENT(
        id = "rent",
        brandSuffix = "rent",
        title = "Rent & Hiring",
        shortPillLabel = "Rent",
        accentColor = Color(0xFFB45309),
        softHeaderColor = Color(0xFFFEF3C7),
        softHeaderDarkColor = Color(0xFF451A03),
        icon = Icons.Rounded.Handyman,
        testTagSuffix = "rent"
    ),
    INDUSTRIAL_CONSTRUCTION(
        id = "industrial_construction",
        brandSuffix = "industrial",
        title = "Industrial & Construction",
        shortPillLabel = "Build",
        accentColor = Color(0xFFB91C1C),
        softHeaderColor = Color(0xFFFEE2E2),
        softHeaderDarkColor = Color(0xFF450A0A),
        icon = Icons.Rounded.Construction,
        testTagSuffix = "industrial_construction"
    );

    companion object {
        val moreSheetVerticals: List<ServiceHubVertical> = listOf(
            HOME_SERVICES,
            LAUNDRY,
            RENT,
            INDUSTRIAL_CONSTRUCTION
        )

        fun fromId(id: String?): ServiceHubVertical? =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) }
    }
}

/**
 * Compact Amazon-style top pill switcher placed at the top of the Home green header.
 * Keeps Print out of this row because Print now lives in the bottom navigation bar.
 */
@Composable
fun HomeServiceSwitcherBar(
    onOpenServiceHub: (ServiceHubVertical) -> Unit,
    modifier: Modifier = Modifier
) {
    var showMoreSheet by rememberSaveable { mutableStateOf(false) }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ServiceSwitcherPill(
            label = "Fresh",
            icon = Icons.Rounded.LocalGroceryStore,
            containerColor = Color.White,
            contentColor = QuickGreenDark,
            borderColor = Color.White.copy(alpha = 0.85f),
            isActive = true,
            onClick = { /* Already on Fresh Home */ },
            modifier = Modifier
                .weight(1f)
                .testTag("service_pill_fresh")
        )
        ServiceSwitcherPill(
            label = ServiceHubVertical.B2B.shortPillLabel,
            icon = ServiceHubVertical.B2B.icon,
            containerColor = ServiceHubVertical.B2B.accentColor,
            contentColor = Color.White,
            borderColor = Color.White.copy(alpha = 0.24f),
            isActive = false,
            onClick = { onOpenServiceHub(ServiceHubVertical.B2B) },
            modifier = Modifier
                .weight(1f)
                .testTag("service_pill_b2b")
        )
        ServiceSwitcherPill(
            label = ServiceHubVertical.EAT_CAFE.shortPillLabel,
            icon = ServiceHubVertical.EAT_CAFE.icon,
            containerColor = ServiceHubVertical.EAT_CAFE.accentColor,
            contentColor = Color.White,
            borderColor = Color.White.copy(alpha = 0.24f),
            isActive = false,
            onClick = { onOpenServiceHub(ServiceHubVertical.EAT_CAFE) },
            modifier = Modifier
                .weight(1f)
                .testTag("service_pill_eat_cafe")
        )
        ServiceSwitcherPill(
            label = ServiceHubVertical.FASHION.shortPillLabel,
            icon = ServiceHubVertical.FASHION.icon,
            containerColor = ServiceHubVertical.FASHION.accentColor,
            contentColor = Color.White,
            borderColor = Color.White.copy(alpha = 0.24f),
            isActive = false,
            onClick = { onOpenServiceHub(ServiceHubVertical.FASHION) },
            modifier = Modifier
                .weight(1f)
                .testTag("service_pill_fashion")
        )
        ServiceSwitcherPill(
            label = ServiceHubVertical.MANPOWER.shortPillLabel,
            icon = ServiceHubVertical.MANPOWER.icon,
            containerColor = ServiceHubVertical.MANPOWER.accentColor,
            contentColor = Color.White,
            borderColor = Color.White.copy(alpha = 0.24f),
            isActive = false,
            onClick = { onOpenServiceHub(ServiceHubVertical.MANPOWER) },
            modifier = Modifier
                .weight(1f)
                .testTag("service_pill_manpower")
        )
        ServiceSwitcherPill(
            label = "More",
            icon = Icons.Rounded.Apps,
            containerColor = Color(0xFF0F766E),
            contentColor = Color.White,
            borderColor = Color.White.copy(alpha = 0.24f),
            isActive = false,
            onClick = { showMoreSheet = true },
            modifier = Modifier
                .weight(1f)
                .testTag("service_pill_more")
        )
    }

    if (showMoreSheet) {
        MoreServicesBottomSheet(
            onDismiss = { showMoreSheet = false },
            onSelectVertical = { vertical ->
                showMoreSheet = false
                onOpenServiceHub(vertical)
            }
        )
    }
}

@Composable
private fun ServiceSwitcherPill(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    borderColor: Color,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(11.dp),
            color = containerColor,
            contentColor = contentColor,
            border = BorderStroke(if (isActive) 1.2.dp else 0.8.dp, borderColor),
            shadowElevation = if (isActive) 2.dp else 0.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 2.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = label,
                    color = contentColor,
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoreServicesBottomSheet(
    onDismiss: () -> Unit,
    onSelectVertical: (ServiceHubVertical) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "More Services",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(14.dp))

            ServiceHubVertical.moreSheetVerticals.forEachIndexed { index, vertical ->
                Surface(
                    onClick = { onSelectVertical(vertical) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("more_service_item_${vertical.testTagSuffix}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(
                                    color = vertical.accentColor.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(11.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = vertical.icon,
                                contentDescription = null,
                                tint = vertical.accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Text(
                            text = vertical.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Open ${vertical.title}",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (index < ServiceHubVertical.moreSheetVerticals.lastIndex) {
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

enum class ServiceHubBottomTab(
    val key: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    CATEGORIES("categories", "Categories", Icons.Rounded.GridView, Icons.Outlined.GridView),
    CART("cart", "Cart", Icons.Rounded.ShoppingCart, Icons.Outlined.ShoppingCart),
    ACCOUNT("account", "Account", Icons.Rounded.Person, Icons.Outlined.Person)
}

/**
 * Full isolated sub-store shell for each separate vertical (Amazon Bazaar / Fresh / Pharmacy style).
 * Gives every segment its own branded header (with X close) and its own dedicated 4-tab bottom bar:
 * Home | Categories | Cart (with live badge) | Account, tinted in that vertical's accent color.
 */
@Composable
fun ServiceHubShellScreen(
    vertical: ServiceHubVertical,
    cartCount: Int,
    onCloseClick: () -> Unit,
    cartContent: @Composable (Modifier) -> Unit,
    accountContent: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean? = null,
    onToggleDarkTheme: ((Boolean) -> Unit)? = null,
    homeContent: (@Composable (Modifier) -> Unit)? = null,
    categoriesContent: (@Composable (Modifier) -> Unit)? = null
) {
    var activeTabKey by rememberSaveable(vertical.id) {
        mutableStateOf(ServiceHubBottomTab.HOME.key)
    }
    val activeTab = ServiceHubBottomTab.entries.firstOrNull { it.key == activeTabKey }
        ?: ServiceHubBottomTab.HOME

    BackHandler(onBack = {
        if (activeTab != ServiceHubBottomTab.HOME) {
            activeTabKey = ServiceHubBottomTab.HOME.key
        } else {
            onCloseClick()
        }
    })

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("service_hub_shell_${vertical.testTagSuffix}")
    ) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (activeTab) {
                ServiceHubBottomTab.HOME -> {
                    if (homeContent != null) {
                        homeContent(Modifier.fillMaxSize())
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            ServiceHubBrandedHeader(
                                vertical = vertical,
                                subtitle = null,
                                onCloseClick = onCloseClick,
                                isDarkTheme = isDarkTheme,
                                onToggleDarkTheme = onToggleDarkTheme
                            )
                            ServiceComingSoonBody(
                                vertical = vertical,
                                title = vertical.title,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                ServiceHubBottomTab.CATEGORIES -> {
                    if (categoriesContent != null) {
                        categoriesContent(Modifier.fillMaxSize())
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            ServiceHubBrandedHeader(
                                vertical = vertical,
                                subtitle = "Categories",
                                onCloseClick = onCloseClick,
                                isDarkTheme = isDarkTheme,
                                onToggleDarkTheme = onToggleDarkTheme
                            )
                            ServiceComingSoonBody(
                                vertical = vertical,
                                title = "${vertical.title} Categories",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                ServiceHubBottomTab.CART -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        ServiceHubBrandedHeader(
                            vertical = vertical,
                            subtitle = "Cart",
                            onCloseClick = onCloseClick,
                            isDarkTheme = isDarkTheme,
                            onToggleDarkTheme = onToggleDarkTheme
                        )
                        cartContent(Modifier.weight(1f).fillMaxWidth())
                    }
                }
                ServiceHubBottomTab.ACCOUNT -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        ServiceHubBrandedHeader(
                            vertical = vertical,
                            subtitle = "Account",
                            onCloseClick = onCloseClick,
                            isDarkTheme = isDarkTheme,
                            onToggleDarkTheme = onToggleDarkTheme
                        )
                        accountContent(Modifier.weight(1f).fillMaxWidth())
                    }
                }
            }
        }

        ServiceHubBottomBar(
            vertical = vertical,
            activeTab = activeTab,
            cartCount = cartCount,
            onSelectTab = { tab -> activeTabKey = tab.key }
        )
    }
}

@Composable
fun ServiceThemeModeChip(
    isDarkTheme: Boolean,
    accentColor: Color,
    onToggleDarkTheme: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "service_theme_mode_toggle"
) {
    val containerColor = if (isDarkTheme) {
        Color.White.copy(alpha = 0.14f)
    } else {
        Color.White.copy(alpha = 0.85f)
    }
    val contentColor = if (isDarkTheme) Color.White else Color(0xFF0F172A)
    val iconTint = if (isDarkTheme) Color(0xFFFDE047) else accentColor
    val label = if (isDarkTheme) "Light" else "Dark"
    val nextModeLabel = if (isDarkTheme) "Switch app to Light Mode" else "Switch app to Dark Mode"

    Surface(
        onClick = { onToggleDarkTheme(!isDarkTheme) },
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDarkTheme) Color.White.copy(alpha = 0.28f) else accentColor.copy(alpha = 0.3f)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                contentDescription = nextModeLabel,
                tint = iconTint,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun ServiceHubBrandedHeader(
    vertical: ServiceHubVertical,
    subtitle: String?,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDarkTheme: Boolean? = null,
    onToggleDarkTheme: ((Boolean) -> Unit)? = null
) {
    val resolvedDarkTheme = isDarkTheme ?: (MaterialTheme.colorScheme.background.luminance() < 0.5f)
    val headerBg = if (resolvedDarkTheme) vertical.softHeaderDarkColor else vertical.softHeaderColor
    val headerTitleColor = if (resolvedDarkTheme) Color.White else Color(0xFF0F172A)
    val accentForText = if (resolvedDarkTheme) {
        lerp(vertical.accentColor, Color.White, 0.45f)
    } else {
        vertical.accentColor
    }

    Surface(
        color = headerBg,
        contentColor = headerTitleColor,
        shadowElevation = 0.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 6.dp)
            ) {
                if (onToggleDarkTheme != null) {
                    ServiceThemeModeChip(
                        isDarkTheme = resolvedDarkTheme,
                        accentColor = accentForText,
                        onToggleDarkTheme = onToggleDarkTheme,
                        testTag = "service_shell_theme_toggle_${vertical.testTagSuffix}",
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 4.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = if (onToggleDarkTheme != null) 80.dp else 48.dp)
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    color = headerTitleColor,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            ) {
                                append("metl ")
                            }
                            withStyle(
                                SpanStyle(
                                    color = accentForText,
                                    fontWeight = FontWeight.Bold
                                )
                            ) {
                                append(vertical.brandSuffix)
                            }
                        },
                        fontSize = 21.sp,
                        letterSpacing = (-0.4).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = headerTitleColor.copy(alpha = 0.72f),
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = onCloseClick,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .testTag("service_shell_close_${vertical.testTagSuffix}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close ${vertical.title}",
                        tint = headerTitleColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            HorizontalDivider(
                color = vertical.accentColor.copy(alpha = if (resolvedDarkTheme) 0.45f else 0.18f),
                thickness = 1.dp
            )
        }
    }
}

@Composable
private fun ServiceHubBottomBar(
    vertical: ServiceHubVertical,
    activeTab: ServiceHubBottomTab,
    cartCount: Int,
    onSelectTab: (ServiceHubBottomTab) -> Unit
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val activeTint = if (isDarkTheme) {
        lerp(vertical.accentColor, Color.White, 0.42f)
    } else {
        vertical.accentColor
    }
    val badgeBg = if (isDarkTheme) lerp(vertical.accentColor, Color.White, 0.18f) else vertical.accentColor

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
    ) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f),
            thickness = 0.8.dp
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            modifier = Modifier.navigationBarsPadding()
        ) {
            ServiceHubBottomTab.entries.forEach { tab ->
                val selected = tab == activeTab
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(tab) },
                    icon = {
                        if (tab == ServiceHubBottomTab.CART && cartCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = badgeBg,
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = if (cartCount > 99) "99+" else "$cartCount",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = "${vertical.title} ${tab.label} ($cartCount items)"
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = "${vertical.title} ${tab.label}"
                            )
                        }
                    },
                    label = {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = activeTint,
                        selectedTextColor = activeTint,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        indicatorColor = activeTint.copy(alpha = 0.12f)
                    ),
                    modifier = Modifier.testTag("service_bottom_tab_${vertical.testTagSuffix}_${tab.key}")
                )
            }
        }
    }
}

@Composable
private fun ServiceComingSoonBody(
    vertical: ServiceHubVertical,
    title: String,
    modifier: Modifier = Modifier
) {
    val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        color = vertical.accentColor.copy(alpha = if (isDarkTheme) 0.24f else 0.12f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = vertical.icon,
                    contentDescription = title,
                    tint = if (isDarkTheme) Color.White else vertical.accentColor,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = vertical.accentColor.copy(alpha = if (isDarkTheme) 0.28f else 0.12f),
                border = BorderStroke(
                    width = 1.dp,
                    color = vertical.accentColor.copy(alpha = if (isDarkTheme) 0.6f else 0.3f)
                )
            ) {
                Text(
                    text = "Coming Soon",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                    color = if (isDarkTheme) Color.White else vertical.accentColor,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                )
            }
        }
    }
}

/**
 * Minimal blank branded shell kept for compatibility.
 */
@Composable
fun ServiceEmptyShellScreen(
    vertical: ServiceHubVertical,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onCloseClick)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ServiceHubBrandedHeader(
            vertical = vertical,
            subtitle = null,
            onCloseClick = onCloseClick
        )
        ServiceComingSoonBody(
            vertical = vertical,
            title = vertical.title,
            modifier = Modifier.weight(1f)
        )
    }
}
