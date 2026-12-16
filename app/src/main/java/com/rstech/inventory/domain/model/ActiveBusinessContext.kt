package com.rstech.inventory.domain.model

data class ActiveBusinessContext(
    val currentUserId: String,
    val currentUserName: String,
    val ownerId: String,
    val role: String,
    val plan: String,
    val isActive: Boolean
) {
    val isMaster: Boolean get() = role == "master"
    val isMember: Boolean get() = role == "member"
    val isAdmin: Boolean get() = role == "admin"
    val isUnlimited: Boolean get() = plan == "unlimited"
    val canManageTeam: Boolean get() = (isMaster && isUnlimited) || isAdmin
}