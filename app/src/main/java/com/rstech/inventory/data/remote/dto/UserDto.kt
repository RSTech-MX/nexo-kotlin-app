package com.rstech.inventory.data.remote.dto

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName
import com.rstech.inventory.domain.model.User
import com.rstech.inventory.domain.model.UserProfile

data class UserDto(
    @get:PropertyName("uid") @set:PropertyName("uid") var uid: String = "",
    @get:PropertyName("nombre") @set:PropertyName("nombre") var nombre: String = "",
    @get:PropertyName("nombre_usuario") @set:PropertyName("nombre_usuario") var nombreUsuario: String = "",
    @get:PropertyName("edad") @set:PropertyName("edad") var edad: Int = 0,
    @get:PropertyName("correo") @set:PropertyName("correo") var correo: String = "",
    @get:PropertyName("rol") @set:PropertyName("rol") var rol: String = "master",
    @get:PropertyName("plan") @set:PropertyName("plan") var plan: String = "free",
    @get:PropertyName("ownerId") @set:PropertyName("ownerId") var ownerId: String = "",
    @get:PropertyName("activo") @set:PropertyName("activo") var activo: Boolean = true,
    @get:PropertyName("fecha_creacion") @set:PropertyName("fecha_creacion") var fechaCreacion: Timestamp? = null,
    @get:PropertyName("fecha_actualizacion") @set:PropertyName("fecha_actualizacion") var fechaActualizacion: Timestamp? = null
)

// Mappers para convertir DTO -> Domain Models
fun UserDto.toDomainUser(): User {
    val resolvedRole = if (rol == "user" || rol.isBlank()) "master" else rol
    val resolvedOwnerId = ownerId.ifBlank { uid }

    return User(
        uid = uid,
        name = nombre,
        username = nombreUsuario,
        age = edad,
        email = correo,
        role = resolvedRole,
        plan = plan.ifBlank { "free" },
        ownerId = resolvedOwnerId,
        active = activo,
        createdAt = fechaCreacion?.toDate(),
        updatedAt = fechaActualizacion?.toDate(),
    )
}

fun UserDto.toDomainUserProfile(): UserProfile {
    val resolvedRole = if (rol == "user" || rol.isBlank()) "master" else rol
    val resolvedOwnerId = ownerId.ifBlank { uid }

    return UserProfile(
        uid = uid,
        name = nombre,
        role = resolvedRole,
        plan = plan.ifBlank { "free" },
        ownerId = resolvedOwnerId
    )
}

fun User.toDto(): UserDto {
    return UserDto(
        uid = uid,
        nombre = name,
        nombreUsuario = username,
        edad = age,
        correo = email,
        rol = role,
        plan = plan,
        ownerId = ownerId.ifBlank { uid },
        activo = active
    )
}