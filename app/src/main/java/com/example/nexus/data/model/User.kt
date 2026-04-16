package com.example.nexus.data.model

enum class UserRole {
    SUPERVISOR,
    WORKER
}

data class User(
    val uid: String = "",
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val role: UserRole = UserRole.WORKER,
    val jobTitle: String = "",
    val department: String = "Safety Operations",
    val isActive: Boolean = true
) {
    /** Convert to a Map for Firestore storage. */
    fun toMap(): Map<String, Any> = mapOf(
        "uid" to uid,
        "id" to id,
        "name" to name,
        "email" to email,
        "role" to role.name,
        "jobTitle" to jobTitle,
        "department" to department,
        "isActive" to isActive
    )

    companion object {
        /** Create a User from a Firestore document map. */
        fun fromMap(map: Map<String, Any?>): User {
            return User(
                uid = map["uid"] as? String ?: "",
                id = map["id"] as? String ?: "",
                name = map["name"] as? String ?: "",
                email = map["email"] as? String ?: "",
                role = try {
                    UserRole.valueOf(map["role"] as? String ?: "WORKER")
                } catch (_: Exception) {
                    UserRole.WORKER
                },
                jobTitle = map["jobTitle"] as? String ?: "",
                department = map["department"] as? String ?: "Safety Operations",
                isActive = map["isActive"] as? Boolean ?: true
            )
        }
    }
}
