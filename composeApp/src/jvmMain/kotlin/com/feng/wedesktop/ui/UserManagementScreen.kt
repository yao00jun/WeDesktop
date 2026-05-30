package com.feng.wedesktop.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.feng.wedesktop.model.User
import com.feng.wedesktop.model.UserForm
import com.feng.wedesktop.model.UserRole
import com.feng.wedesktop.model.UserStatus
import com.feng.wedesktop.ui.components.GlassBackground
import com.feng.wedesktop.ui.components.GlassCard
import com.feng.wedesktop.viewmodel.UserManagementViewModel
import com.feng.wedesktop.viewmodel.UserStatistics

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserManagementScreen(
    viewModel: UserManagementViewModel = remember { UserManagementViewModel() },
    onLogout: () -> Unit = {}
) {
    var showDeleteConfirmDialog by remember { mutableStateOf<User?>(null) }
    val filteredUsers by remember(viewModel.searchKeyword) {
        derivedStateOf { viewModel.getFilteredUsers() }
    }

    GlassBackground(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 顶部栏
            GlassCard(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                shape = RoundedCornerShape(16.dp),
                glassColor = Color(0x25FFFFFF)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "用户管理",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = viewModel.searchKeyword,
                            onValueChange = { viewModel.searchUsers(it) },
                            placeholder = { Text("搜索用户...", color = Color(0x88FFFFFF), fontSize = 13.sp) },
                            singleLine = true,
                            modifier = Modifier.width(220.dp).height(48.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color(0xDDFFFFFF),
                                focusedBorderColor = Color(0xFF7B8CDE),
                                unfocusedBorderColor = Color(0x44FFFFFF),
                                focusedContainerColor = Color(0x18FFFFFF),
                                unfocusedContainerColor = Color(0x0AFFFFFF),
                                cursorColor = Color(0xFF7B8CDE)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Button(
                            onClick = { viewModel.openAddUserDialog() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5B6CD9)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("+ 添加用户", color = Color.White, fontSize = 13.sp)
                        }
                        TextButton(onClick = onLogout) {
                            Text("退出", color = Color(0xAAFFFFFF), fontSize = 13.sp)
                        }
                    }
                }
            }

            // 统计卡片行
            val stats = viewModel.getUserStatistics()
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatChip("总用户", stats.totalUsers, Color(0xFF7B8CDE), Modifier.weight(1f))
                StatChip("活跃", stats.activeUsers, Color(0xFF4CAF7D), Modifier.weight(1f))
                StatChip("停用", stats.inactiveUsers, Color(0xFFFF6B8A), Modifier.weight(1f))
                StatChip("待审", stats.pendingUsers, Color(0xFFFFB347), Modifier.weight(1f))
                StatChip("管理员", stats.adminUsers, Color(0xFF9B8FC0), Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 用户列表
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredUsers) { user ->
                    UserListItem(
                        user = user,
                        onEdit = { viewModel.openEditUserDialog(user) },
                        onDelete = { showDeleteConfirmDialog = user }
                    )
                }
            }
        }
    }

    // 用户表单对话框
    if (viewModel.showDialog) {
        Dialog(onDismissRequest = { viewModel.closeDialog() }) {
            GlassCard(
                modifier = Modifier.width(400.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                UserFormContent(
                    form = viewModel.userForm,
                    onDismiss = { viewModel.closeDialog() },
                    onSave = {
                        viewModel.updateForm(it)
                        viewModel.saveUser()
                    }
                )
            }
        }
    }

    // 删除确认对话框
    showDeleteConfirmDialog?.let { user ->
        Dialog(onDismissRequest = { showDeleteConfirmDialog = null }) {
            GlassCard(
                modifier = Modifier.width(340.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("删除用户", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text(
                        "确定要删除用户 \"${user.name}\" 吗？此操作不可恢复。",
                        color = Color(0xCCFFFFFF),
                        fontSize = 14.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
                    ) {
                        TextButton(onClick = { showDeleteConfirmDialog = null }) {
                            Text("取消", color = Color(0xAAFFFFFF))
                        }
                        Button(
                            onClick = {
                                viewModel.deleteUser(user)
                                showDeleteConfirmDialog = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("删除")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatChip(label: String, value: Int, accent: Color, modifier: Modifier = Modifier) {
    GlassCard(
        modifier = modifier.padding(bottom = 8.dp),
        shape = RoundedCornerShape(14.dp),
        glassColor = Color(0x18FFFFFF)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value.toString(), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = accent)
            Text(label, fontSize = 12.sp, color = Color(0xAAFFFFFF))
        }
    }
}

@Composable
private fun UserListItem(
    user: User,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val statusColor = when (user.status) {
        UserStatus.ACTIVE -> Color(0xFF4CAF7D)
        UserStatus.INACTIVE -> Color(0xFFFF6B8A)
        UserStatus.PENDING -> Color(0xFFFFB347)
    }
    val roleColor = when (user.role) {
        UserRole.ADMIN -> Color(0xFF9B8FC0)
        UserRole.MANAGER -> Color(0xFF7B8CDE)
        UserRole.USER -> Color(0xAAFFFFFF)
    }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        glassColor = Color(0x14FFFFFF)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 头像
            GlassCard(
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(12.dp),
                glassColor = Color(0x33AABBFF)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = user.name.take(1),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(user.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Text(user.email, fontSize = 12.sp, color = Color(0xAAFFFFFF))
                Text(user.phone, fontSize = 12.sp, color = Color(0x88FFFFFF))
            }

            // 角色标签
            GlassCard(
                shape = RoundedCornerShape(8.dp),
                glassColor = Color(roleColor.red, roleColor.green, roleColor.blue, 0.2f)
            ) {
                Text(
                    text = user.role.name,
                    fontSize = 11.sp,
                    color = roleColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // 状态标签
            GlassCard(
                shape = RoundedCornerShape(8.dp),
                glassColor = Color(statusColor.red, statusColor.green, statusColor.blue, 0.2f)
            ) {
                Text(
                    text = when (user.status) {
                        UserStatus.ACTIVE -> "活跃"
                        UserStatus.INACTIVE -> "停用"
                        UserStatus.PENDING -> "待审"
                    },
                    fontSize = 11.sp,
                    color = statusColor,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // 操作按钮
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(
                    onClick = onEdit,
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF7B8CDE))
                ) { Text("编辑", fontSize = 13.sp) }
                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFF6B8A))
                ) { Text("删除", fontSize = 13.sp) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UserFormContent(
    form: UserForm,
    onDismiss: () -> Unit,
    onSave: (UserForm) -> Unit
) {
    var localForm by remember { mutableStateOf(form) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color(0xDDFFFFFF),
        focusedBorderColor = Color(0xFF7B8CDE),
        unfocusedBorderColor = Color(0x55FFFFFF),
        cursorColor = Color(0xFF7B8CDE),
        focusedContainerColor = Color(0x15FFFFFF),
        unfocusedContainerColor = Color(0x0AFFFFFF)
    )
    val fieldShape = RoundedCornerShape(12.dp)

    Column(
        modifier = Modifier.padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = if (form.id == null) "添加用户" else "编辑用户",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        OutlinedTextField(
            value = localForm.name,
            onValueChange = { localForm = localForm.copy(name = it) },
            label = { Text("姓名", color = Color(0xAAFFFFFF)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors,
            shape = fieldShape
        )
        OutlinedTextField(
            value = localForm.email,
            onValueChange = { localForm = localForm.copy(email = it) },
            label = { Text("邮箱", color = Color(0xAAFFFFFF)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors,
            shape = fieldShape
        )
        OutlinedTextField(
            value = localForm.phone,
            onValueChange = { localForm = localForm.copy(phone = it) },
            label = { Text("手机号", color = Color(0xAAFFFFFF)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = fieldColors,
            shape = fieldShape
        )

        // 角色选择
        RoleSelector(
            selectedRole = localForm.role,
            onRoleSelected = { localForm = localForm.copy(role = it) },
            fieldColors = fieldColors
        )

        // 状态选择
        StatusSelector(
            selectedStatus = localForm.status,
            onStatusSelected = { localForm = localForm.copy(status = it) },
            fieldColors = fieldColors
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
        ) {
            TextButton(onClick = onDismiss) {
                Text("取消", color = Color(0xAAFFFFFF))
            }
            Button(
                onClick = { onSave(localForm) },
                enabled = localForm.isValid(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF5B6CD9),
                    disabledContainerColor = Color(0x445B6CD9)
                )
            ) {
                Text("保存")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RoleSelector(
    selectedRole: UserRole,
    onRoleSelected: (UserRole) -> Unit,
    fieldColors: TextFieldColors
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = selectedRole.name,
            onValueChange = {},
            readOnly = true,
            label = { Text("角色", color = Color(0xAAFFFFFF)) },
            trailingIcon = {
                TextButton(onClick = { expanded = true }) { Text("▼", color = Color(0xFF7B8CDE)) }
            },
            modifier = Modifier.fillMaxWidth().clickable { expanded = true },
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp)
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            UserRole.entries.forEach { role ->
                DropdownMenuItem(
                    text = { Text(role.name) },
                    onClick = { onRoleSelected(role); expanded = false }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StatusSelector(
    selectedStatus: UserStatus,
    onStatusSelected: (UserStatus) -> Unit,
    fieldColors: TextFieldColors
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = selectedStatus.name,
            onValueChange = {},
            readOnly = true,
            label = { Text("状态", color = Color(0xAAFFFFFF)) },
            trailingIcon = {
                TextButton(onClick = { expanded = true }) { Text("▼", color = Color(0xFF7B8CDE)) }
            },
            modifier = Modifier.fillMaxWidth().clickable { expanded = true },
            colors = fieldColors,
            shape = RoundedCornerShape(12.dp)
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            UserStatus.entries.forEach { status ->
                DropdownMenuItem(
                    text = { Text(status.name) },
                    onClick = { onStatusSelected(status); expanded = false }
                )
            }
        }
    }
}
