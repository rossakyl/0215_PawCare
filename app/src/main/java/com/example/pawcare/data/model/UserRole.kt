package com.example.pawcare.data.model

enum class UserRole(val value: String) {
    ADMIN("admin"),
    OWNER("owner");

    companion object {
        fun fromString(role: String?): UserRole {
            return entries.find { it.value.equals(role, ignoreCase = true) } ?: OWNER
        }
    }
}