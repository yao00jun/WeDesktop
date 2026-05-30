package com.feng.wedesktop.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import com.feng.wedesktop.model.UserForm
import com.feng.wedesktop.repository.UserRepository
import com.feng.wedesktop.ui.components.GlassBackground
import com.feng.wedesktop.ui.components.GlassCard
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val isFormValid = name.isNotBlank() && email.isNotBlank() && phone.isNotBlank() &&
            password.isNotBlank() && confirmPassword.isNotBlank() && password == confirmPassword

    val scrollState = rememberScrollState()

    GlassBackground(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            GlassCard(
                modifier = Modifier
                    .width(460.dp)
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(40.dp)
                        .verticalScroll(scrollState),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 标题
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "创建账户",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "填写信息完成注册",
                            fontSize = 14.sp,
                            color = Color(0xAAFFFFFF)
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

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

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorMessage = null },
                        label = { Text("姓名", color = Color(0xAAFFFFFF)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors,
                        shape = fieldShape
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMessage = null },
                        label = { Text("邮箱", color = Color(0xAAFFFFFF)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors,
                        shape = fieldShape
                    )

                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it; errorMessage = null },
                        label = { Text("手机号", color = Color(0xAAFFFFFF)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors,
                        shape = fieldShape
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = null },
                        label = { Text("密码", color = Color(0xAAFFFFFF)) },
                        singleLine = true,
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            TextButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Text(if (isPasswordVisible) "隐藏" else "显示", color = Color(0xFF7B8CDE), fontSize = 12.sp)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors,
                        shape = fieldShape
                    )

                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; errorMessage = null },
                        label = { Text("确认密码", color = Color(0xAAFFFFFF)) },
                        singleLine = true,
                        visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            TextButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) {
                                Text(if (isConfirmPasswordVisible) "隐藏" else "显示", color = Color(0xFF7B8CDE), fontSize = 12.sp)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = fieldColors,
                        shape = fieldShape
                    )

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

                    Button(
                        onClick = {
                            isLoading = true
                            errorMessage = null
                            CoroutineScope(Dispatchers.IO).launch {
                                val form = UserForm(name = name, email = email, phone = phone)
                                val success = UserRepository.register(form, password)
                                withContext(Dispatchers.Main) {
                                    if (success) onRegisterSuccess()
                                    else errorMessage = "注册失败，该邮箱已被注册"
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
                            Text("注册", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("已有账号？", color = Color(0xAAFFFFFF), fontSize = 14.sp)
                        TextButton(onClick = onNavigateToLogin) {
                            Text("立即登录", color = Color(0xFF7B8CDE), fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}
