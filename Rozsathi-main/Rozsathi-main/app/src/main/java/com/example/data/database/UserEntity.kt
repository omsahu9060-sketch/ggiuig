package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val phone: String,
    val name: String,
    val role: String, // "CUSTOMER" or "WORKER"
    val villageAddress: String,
    val avatarResName: String = "avatar_default",
    val category: String = "", // "Rajmistri", "Electrician", "Plumber", etc.
    val experienceYears: Int = 0,
    val description: String = "",
    val isOnline: Boolean = true
)
