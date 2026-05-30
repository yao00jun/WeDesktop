package com.feng.wedesktop.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feng.wedesktop.model.UserRole
import com.feng.wedesktop.ui.components.GlassBackground
import com.feng.wedesktop.viewmodel.GanzhiViewModel
import com.feng.wedesktop.viewmodel.TarotViewModel
import com.feng.wedesktop.viewmodel.ZodiacViewModel

@Composable
fun MainAppScreen() {
    var currentScreen by remember { mutableStateOf(AppScreen.Login) }
    var isLoggedIn by remember { mutableStateOf(false) }
    var currentUserId by remember { mutableStateOf(0) }
    var currentUserRole by remember { mutableStateOf(UserRole.USER) }

    when {
        !isLoggedIn -> {
            when (currentScreen) {
                AppScreen.Login -> LoginScreen(
                    onLoginSuccess = { userId, userRole ->
                        currentUserId = userId
                        currentUserRole = userRole
                        isLoggedIn = true
                        currentScreen = AppScreen.Main
                    },
                    onNavigateToRegister = { currentScreen = AppScreen.Register }
                )
                AppScreen.Register -> RegisterScreen(
                    onRegisterSuccess = { currentScreen = AppScreen.Login },
                    onNavigateToLogin = { currentScreen = AppScreen.Login }
                )
                else -> LoginScreen(
                    onLoginSuccess = { userId, userRole ->
                        currentUserId = userId
                        currentUserRole = userRole
                        isLoggedIn = true
                        currentScreen = AppScreen.Main
                    },
                    onNavigateToRegister = { currentScreen = AppScreen.Register }
                )
            }
        }
        else -> {
            MainContent(
                userId = currentUserId,
                userRole = currentUserRole,
                onLogout = {
                    isLoggedIn = false
                    currentUserId = 0
                    currentUserRole = UserRole.USER
                    currentScreen = AppScreen.Login
                }
            )
        }
    }
}

@Composable
private fun MainContent(userId: Int, userRole: UserRole, onLogout: () -> Unit) {
    var selectedTab by remember { mutableStateOf(0) }
    val tarotViewModel = remember(userId) { TarotViewModel(userId) }
    val zodiacViewModel = remember { ZodiacViewModel() }
    val ganzhiViewModel = remember { GanzhiViewModel() }

    val canManageUsers = userRole == UserRole.ADMIN || userRole == UserRole.MANAGER

    val tabs = buildList {
        if (canManageUsers) add("用户管理")
        add("塔罗占卜")
        add("星座运势")
        add("天干地支")
    }
    val tabIcons = buildList {
        if (canManageUsers) add("��")
        add("🃏")
        add("✨")
        add("☯")
    }

    GlassBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            // 非管理员显示顶部退出栏
            if (!canManageUsers) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onLogout) {
                        Text("退出登录", color = Color(0xAAFFFFFF), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
            // 内容区域
            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    0 -> if (canManageUsers) UserManagementScreen(onLogout = onLogout) else TarotScreen(viewModel = tarotViewModel)
                    1 -> if (canManageUsers) TarotScreen(viewModel = tarotViewModel) else ZodiacScreen(viewModel = zodiacViewModel)
                    2 -> if (canManageUsers) ZodiacScreen(viewModel = zodiacViewModel) else GanzhiScreen(viewModel = ganzhiViewModel, userId = userId)
                    3 -> GanzhiScreen(viewModel = ganzhiViewModel, userId = userId)
                }
            }

            // 底部导航栏
            NavigationBar(
                containerColor = Color(0xCC0D0F1A),
                contentColor = Color(0xFFBEC4FF),
                tonalElevation = 0.dp
            ) {
                tabs.forEachIndexed { index, title ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Text(tabIcons[index], fontSize = 20.sp)
                        },
                        label = {
                            Text(
                                title,
                                fontSize = 12.sp,
                                color = if (selectedTab == index)
                                    Color(0xFF7B8CDE) else Color(0xFF9BA0C0)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF7B8CDE),
                            indicatorColor = Color(0x337B8CDE)
                        )
                    )
                }
            }
        }
    }
}

enum class AppScreen {
    Login, Register, Main
}
