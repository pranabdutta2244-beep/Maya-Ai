package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CenterFocusWeak
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppTab
import com.example.ui.theme.CoralAlert
import com.example.ui.theme.IceBlueAccent
import com.example.ui.theme.IceBlueDeep
import com.example.ui.theme.IceCardHighlight
import com.example.ui.theme.IceCardShadow
import com.example.ui.theme.IceCardSurface
import com.example.ui.theme.IceChipBlueBg
import com.example.ui.theme.IceChipBlueText
import com.example.ui.theme.IceInkPrimary
import com.example.ui.theme.IceInkSecondary
import com.example.ui.theme.MidnightCardBorder
import com.example.ui.theme.MidnightCardGlass
import com.example.ui.theme.MidnightGlowBlue
import com.example.ui.theme.MidnightGlowCyan
import com.example.ui.theme.MintBadgeBg
import com.example.ui.theme.MintBadgeCheck
import com.example.ui.theme.WarmPendingBg
import com.example.ui.theme.WarmPendingText

@Composable
fun MayaTopBar(
    title: String,
    darkGlass: Boolean,
    hasNotificationDot: Boolean = false,
    onMenuClick: () -> Unit,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RoundHeaderIconButton(
            icon = Icons.Rounded.Menu,
            contentDescription = "Open menu",
            darkGlass = darkGlass,
            testTag = "header_menu_button",
            onClick = onMenuClick
        )
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 23.sp),
            color = if (darkGlass) Color.White else IceInkPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Box {
            RoundHeaderIconButton(
                icon = Icons.Outlined.Notifications,
                contentDescription = "Auto-reply inbox and alerts",
                darkGlass = darkGlass,
                testTag = "header_notifications_button",
                onClick = onNotificationClick
            )
            if (hasNotificationDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-6).dp, y = 6.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(CoralAlert)
                        .border(1.5.dp, if (darkGlass) Color(0xFF0E182D) else IceCardHighlight, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun RoundHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    darkGlass: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val bg = if (darkGlass) MidnightCardGlass else IceCardSurface
    val borderColor = if (darkGlass) MidnightCardBorder else IceCardHighlight
    val iconTint = if (darkGlass) Color.White else IceInkPrimary
    Surface(
        modifier = Modifier
            .size(48.dp)
            .shadow(
                elevation = if (darkGlass) 4.dp else 10.dp,
                shape = CircleShape,
                ambientColor = if (darkGlass) Color.Black else IceCardShadow,
                spotColor = if (darkGlass) Color.Black else IceCardShadow
            )
            .testTag(testTag),
        shape = CircleShape,
        color = bg,
        border = BorderStroke(1.dp, borderColor),
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
fun NeumorphicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 24,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    val baseModifier = modifier
        .shadow(
            elevation = 10.dp,
            shape = shape,
            ambientColor = IceCardShadow.copy(alpha = 0.7f),
            spotColor = IceCardShadow.copy(alpha = 0.85f)
        )
    if (onClick != null) {
        Surface(
            modifier = baseModifier,
            shape = shape,
            color = IceCardSurface,
            border = BorderStroke(1.2.dp, IceCardHighlight),
            onClick = onClick,
            content = content
        )
    } else {
        Surface(
            modifier = baseModifier,
            shape = shape,
            color = IceCardSurface,
            border = BorderStroke(1.2.dp, IceCardHighlight),
            content = content
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 22,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    if (onClick != null) {
        Surface(
            modifier = modifier,
            shape = shape,
            color = MidnightCardGlass,
            border = BorderStroke(1.dp, MidnightCardBorder),
            onClick = onClick,
            content = content
        )
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = MidnightCardGlass,
            border = BorderStroke(1.dp, MidnightCardBorder),
            content = content
        )
    }
}

@Composable
fun PrimaryGradientButton(
    text: String,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(26.dp)
    val gradient = if (enabled) {
        Brush.horizontalGradient(listOf(Color(0xFF7BC0FF), Color(0xFF348CF2)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFFB5D4FA), Color(0xFF8BBDF6)))
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .shadow(10.dp, shape, ambientColor = IceBlueAccent.copy(alpha = 0.5f), spotColor = IceBlueDeep.copy(alpha = 0.45f))
            .clip(shape)
            .background(gradient)
            .border(1.dp, Color.White.copy(alpha = 0.5f), shape)
            .testTag(testTag)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) IceInkPrimary else IceInkPrimary.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (enabled) IceInkPrimary else IceInkPrimary.copy(alpha = 0.55f)
            )
        }
    }
}

@Composable
fun StatusPillBadge(
    isDone: Boolean,
    doneLabel: String = "Chalu hai",
    pendingLabel: String = "Baaki hai"
) {
    if (isDone) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(MintBadgeBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = doneLabel,
                tint = MintBadgeCheck,
                modifier = Modifier.size(18.dp)
            )
        }
    } else {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = WarmPendingBg
        ) {
            Text(
                text = pendingLabel,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = WarmPendingText,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun MayaFloatingBottomNav(
    currentTab: AppTab,
    darkGlass: Boolean,
    isListening: Boolean,
    onTabSelected: (AppTab) -> Unit,
    onMicClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulse by rememberInfiniteTransition(label = "micPulse").animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.16f else 1.05f,
        animationSpec = infiniteRepeatable(tween(if (isListening) 650 else 1600), RepeatMode.Reverse),
        label = "pulseScale"
    )

    val dockColor = if (darkGlass) Color(0xE013223F) else IceCardSurface.copy(alpha = 0.96f)
    val dockBorder = if (darkGlass) MidnightCardBorder else IceCardHighlight

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(28.dp),
                    ambientColor = if (darkGlass) Color.Black else IceCardShadow,
                    spotColor = if (darkGlass) Color.Black else IceCardShadow
                ),
            shape = RoundedCornerShape(28.dp),
            color = dockColor,
            border = BorderStroke(1.dp, dockBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BottomNavItem(
                    label = "Home",
                    selected = currentTab == AppTab.HOME,
                    darkGlass = darkGlass,
                    selectedIcon = Icons.Rounded.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    testTag = "nav_home",
                    onClick = { onTabSelected(AppTab.HOME) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = "Scan",
                    selected = currentTab == AppTab.SCAN,
                    darkGlass = darkGlass,
                    selectedIcon = Icons.Rounded.CenterFocusWeak,
                    unselectedIcon = Icons.Rounded.CenterFocusWeak,
                    testTag = "nav_scan",
                    onClick = { onTabSelected(AppTab.SCAN) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(68.dp))
                BottomNavItem(
                    label = "Yaadein",
                    selected = currentTab == AppTab.YAADEIN,
                    darkGlass = darkGlass,
                    selectedIcon = Icons.Rounded.Psychology,
                    unselectedIcon = Icons.Outlined.Psychology,
                    testTag = "nav_yaadein",
                    onClick = { onTabSelected(AppTab.YAADEIN) },
                    modifier = Modifier.weight(1f)
                )
                BottomNavItem(
                    label = "Chat",
                    selected = currentTab == AppTab.CHAT,
                    darkGlass = darkGlass,
                    selectedIcon = Icons.Rounded.ChatBubble,
                    unselectedIcon = Icons.Outlined.ChatBubbleOutline,
                    testTag = "nav_chat",
                    onClick = { onTabSelected(AppTab.CHAT) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Raised glowing center Mic Orb (matches Screenshots 1 & 4)
        Box(
            modifier = Modifier
                .offset(y = (-14).dp)
                .size(72.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(70.dp)
                    .scale(pulse)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                MidnightGlowCyan.copy(alpha = if (isListening) 0.72f else 0.45f),
                                MidnightGlowBlue.copy(alpha = 0.08f)
                            )
                        )
                    )
            )
            Surface(
                modifier = Modifier
                    .size(58.dp)
                    .shadow(12.dp, CircleShape, ambientColor = MidnightGlowBlue, spotColor = MidnightGlowBlue)
                    .testTag("nav_mic_orb"),
                shape = CircleShape,
                color = Color.Transparent,
                border = BorderStroke(2.dp, Color.White.copy(alpha = 0.85f)),
                onClick = onMicClick
            ) {
                Box(
                    modifier = Modifier.background(
                        Brush.verticalGradient(
                            if (isListening) listOf(Color(0xFF8BE2FF), Color(0xFF287FF0))
                            else listOf(Color(0xFFEFF6FF), Color(0xFFD0E7FF))
                        )
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Mic,
                        contentDescription = "Maya se baat karne ke liye bolo",
                        tint = if (isListening) Color.White else IceBlueDeep,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    selected: Boolean,
    darkGlass: Boolean,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBg = Brush.verticalGradient(listOf(Color(0xFF8CC8FF), Color(0xFF3E95F5)))
    val tint = when {
        selected && darkGlass -> Color(0xFF0C1A34)
        selected -> IceInkPrimary
        darkGlass -> Color(0xFFB5C7E8)
        else -> IceInkSecondary
    }
    Box(
        modifier = modifier
            .height(52.dp)
            .clip(RoundedCornerShape(20.dp))
            .then(if (selected) Modifier.background(activeBg) else Modifier)
            .testTag(testTag)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 10.sp
                ),
                color = tint,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SoftIconBadge(
    icon: ImageVector,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(if (active) MintBadgeBg else IceChipBlueBg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) MintBadgeCheck else IceChipBlueText,
            modifier = Modifier.size(22.dp)
        )
    }
}
