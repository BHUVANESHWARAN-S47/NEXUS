package com.example.nexus.data

import com.example.nexus.data.model.User
import com.example.nexus.data.model.UserRole

/**
 * Fallback demo data — used when Firestore fetch fails or for offline preview.
 * Real data comes from Firebase Firestore via AuthManager.fetchWorkers().
 */
object DemoData {

    val users = mutableListOf(
        User(
            uid = "demo-sup-001",
            id = "SUP-001",
            name = "Ahmed Hassan",
            email = "ahmed@nexus.com",
            role = UserRole.SUPERVISOR,
            jobTitle = "Safety Manager",
            department = "Safety Operations"
        ),
        User(
            uid = "demo-wrk-001",
            id = "WRK-001",
            name = "Sara Ali",
            email = "sara@nexus.com",
            role = UserRole.WORKER,
            jobTitle = "Site Engineer",
            department = "Engineering"
        ),
        User(
            uid = "demo-wrk-002",
            id = "WRK-002",
            name = "Omar Khalid",
            email = "omar@nexus.com",
            role = UserRole.WORKER,
            jobTitle = "Technician",
            department = "Maintenance"
        ),
        User(
            uid = "demo-wrk-003",
            id = "WRK-003",
            name = "Mike Johnson",
            email = "mike@nexus.com",
            role = UserRole.WORKER,
            jobTitle = "Site Foreman",
            department = "Construction"
        ),
        User(
            uid = "demo-wrk-004",
            id = "WRK-004",
            name = "Emily Davis",
            email = "emily@nexus.com",
            role = UserRole.WORKER,
            jobTitle = "Safety Officer",
            department = "Safety Operations"
        ),
        User(
            uid = "demo-wrk-005",
            id = "WRK-005",
            name = "David Brown",
            email = "david@nexus.com",
            role = UserRole.WORKER,
            jobTitle = "Surveyor",
            department = "Engineering",
            isActive = false
        ),
        User(
            uid = "demo-wrk-006",
            id = "WRK-006",
            name = "Jennifer Wilson",
            email = "jennifer@nexus.com",
            role = UserRole.WORKER,
            jobTitle = "Inspector",
            department = "Quality Assurance"
        )
    )

    fun getWorkers(): List<User> {
        return users.filter { it.role == UserRole.WORKER }
    }
}
