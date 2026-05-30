package com.feng.wedesktop.model

/**
 * 用户数据模型
 */
data class User(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.USER,
    val status: UserStatus = UserStatus.ACTIVE
)

/**
 * 用户角色
 */
enum class UserRole {
    ADMIN,
    MANAGER,
    USER
}

/**
 * 用户状态
 */
enum class UserStatus {
    ACTIVE,
    INACTIVE,
    PENDING
}

/**
 * 用户表单数据
 */
data class UserForm(
    val id: Int? = null,
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: UserRole = UserRole.USER,
    val status: UserStatus = UserStatus.ACTIVE
) {
    fun isValid(): Boolean {
        return name.isNotBlank() && email.isNotBlank() && phone.isNotBlank()
    }
}
