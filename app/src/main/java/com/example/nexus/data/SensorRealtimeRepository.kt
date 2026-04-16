package com.example.nexus.data

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

/**
 * Realtime Database accessor for the latest sensor payload.
 * Expected node path: sensors/{deviceId}/latest
 */
object SensorRealtimeRepository {

    data class SensorPayload(
        val fallRiskPercent: Int = 0,
        val fallCountToday: Int = 0,
        val coPpm: Int = 0,
        val h2sPpm: Int = 0,
        val timestamp: Long = 0L
    )

    private val rootRef = FirebaseDatabase.getInstance("https://nexus-4bc52-default-rtdb.firebaseio.com").reference

    fun observeLatestSensor(
        deviceId: String,
        onUpdate: (SensorPayload?) -> Unit,
        onError: (String) -> Unit = {}
    ): ValueEventListener {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!snapshot.exists()) {
                    onUpdate(null)
                    return
                }
                onUpdate(snapshot.toSensorPayload())
            }

            override fun onCancelled(error: DatabaseError) {
                onError(error.message)
            }
        }

        rootRef.child("sensors").child(deviceId).child("latest")
            .addValueEventListener(listener)

        return listener
    }

    fun removeLatestSensorObserver(deviceId: String, listener: ValueEventListener) {
        rootRef.child("sensors").child(deviceId).child("latest")
            .removeEventListener(listener)
    }

    fun pushInitialDataIfEmpty(deviceId: String) {
        val ref = rootRef.child("sensors").child(deviceId).child("latest")
        ref.get().addOnSuccessListener { snapshot ->
            if (!snapshot.exists()) {
                val defaultPayload = mapOf(
                    "fallRiskPercent" to 0,
                    "fallCountToday" to 0,
                    "coPpm" to 0,
                    "h2sPpm" to 0,
                    "timestamp" to System.currentTimeMillis()
                )
                ref.setValue(defaultPayload)
            }
        }
    }

    private fun DataSnapshot.toSensorPayload(): SensorPayload {
        fun intValue(key: String): Int {
            val value = child(key).value
            return when (value) {
                is Long -> value.toInt()
                is Int -> value
                is Double -> value.toInt()
                is String -> value.toIntOrNull() ?: 0
                else -> 0
            }
        }

        fun longValue(key: String): Long {
            val value = child(key).value
            return when (value) {
                is Long -> value
                is Int -> value.toLong()
                is Double -> value.toLong()
                is String -> value.toLongOrNull() ?: 0L
                else -> 0L
            }
        }

        return SensorPayload(
            fallRiskPercent = intValue("fallRiskPercent").coerceIn(0, 100),
            fallCountToday = intValue("fallCountToday").coerceAtLeast(0),
            coPpm = intValue("coPpm").coerceAtLeast(0),
            h2sPpm = intValue("h2sPpm").coerceAtLeast(0),
            timestamp = longValue("timestamp")
        )
    }
}
