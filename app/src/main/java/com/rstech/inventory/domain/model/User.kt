package com.rstech.inventory.domain.model

import java.util.Date

data class User(
    val uid: String = "",
    val name: String,
    val username: String,
    val age: Int,
    val email: String,
    val role: String = "master",
    val plan: String = "free",
    val ownerId: String = "",
    val active: Boolean = true,
    val createdAt: Date? = null,
    val updatedAt: Date? = null
) {
    val isMaster: Boolean
        get() = role == "master"

    val isMember: Boolean
        get() = role == "member"

    val isAdmin: Boolean
        get() = role == "admin"

    val isUnlimited: Boolean
        get() = plan == "unlimited"

    val canManageTeam: Boolean
        get() = (isMaster && isUnlimited) || isAdmin

    val effectiveOwnerId: String
        get() = ownerId.ifBlank { uid }
}