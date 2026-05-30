package com.feng.wedesktop.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.feng.wedesktop.model.UserRole
import com.feng.wedesktop.repository.UserRepository
import com.feng.wedesktop.ui.components.GlassBackground
import com.feng.wedesktop.ui.components.GlassCard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LoginScreen(
    onLoginSuccess: (userId: Int, userRole: UserRole) -> Unit,
    onNavigateToRegister: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isFormValid = email.isNotBlank() && password.isNotBlank()

    GlassBackground(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier
                    .width(420.dp)
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Logo 区域
                    GlassCard(
                        modifier = Modifier.size(72.dp),
                        shape = RoundedCornerShape(18.dp),
                        glassColor = Color(0x44AABBFF)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "✦",
                                fontSize = 32.sp,
                                color = Color.White
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "欢迎回来",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "登录您的账户",
                            fontSize = 14.sp,
                            color = Color(0xAAFFFFFF)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // 邮箱输入
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMessage = null },
                        label = { Text("邮箱", color = Color(0xAAFFFFFF)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color(0xDDFFFFFF),
                            focusedBorderColor = Color(0xFF7B8CDE),
                            unfocusedBorderColor = Color(0x55FFFFFF),
                            cursorColor = Color(0xFF7B8CDE),
                            focusedContainerColor = Color(0x15FFFFFF),
                            unfocusedContainerColor = Color(0x0AFFFFFF)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // 密码输入
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = null },
                        label = { Text("密码", color = Color(0xAAFFFFFF)) },
                        singleLine = true,
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            TextButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Text(
                                    if (isPasswordVisible) "隐藏" else "显示",
                                    color = Color(0xFF7B8CDE),
                                    fontSize = 12.sp
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color(0xDDFFFFFF),
                            focusedBorderColor = Color(0xFF7B8CDE),
                            unfocusedBorderColor = Color(0x55FFFFFF),
                            cursorColor = Color(0xFF7B8CDE),
                            focusedContainerColor = Color(0x15FFFFFF),
                            unfocusedContainerColor = Color(0x0AFFFFFF)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    // 错误提示
                    errorMessage?.let { msg ->
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            glassColor = Color(0x33FF4466)
                        ) {
                            Text(
                                text = msg,
                                color = Color(0xFFFF8099),
                                fontSize = 13.sp,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    // 登录按钮
                    Button(
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            CoroutineScope(Dispatchers.IO).launch {
                                val user = UserRepository.login(email, password)
                                withContext(Dispatchers.Main) {
                                    if (user != null) {
                                        onLoginSuccess(user.id, user.role)
                                    } else {
                                        errorMessage = "邮箱或密码错误"
                                    }
                                    isLoading = false
                                }
                            }
                        },
                        enabled = isFormValid && !isLoading,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF5B6CD9),
                            disabledContainerColor = Color(0x445B6CD9)
                        )
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("登录", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    // 注册链接
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("还没有账号？", color = Color(0xAAFFFFFF), fontSize = 14.sp)
                        TextButton(onClick = onNavigateToRegister) {
                            Text("立即注册", color = Color(0xFF7B8CDE), fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

private fun isValidEmail(email: String): Boolean {
    return email.contains("@") && email.contains(".")
}
