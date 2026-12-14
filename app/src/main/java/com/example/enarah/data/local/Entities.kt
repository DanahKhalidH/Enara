package com.example.enarah.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Room tables. Each entity is one table in the local database (enarah.db).

@Entity(tableName = "schools")
data class SchoolEntity(
    @PrimaryKey val id: String,
    val position: Int,
    val initials: String,
    val name: String,
    val city: String,
    val type: String,
    val rating: String,
    val reviewCount: Int,
    val levels: List<String>,
    val tagline: String,
    val services: List<String>,
    val specialists: List<String>,
    val phone: String,
    val whatsapp: String,
    val email: String,
    val latitude: Double? = null,
    val longitude: Double? = null
)

@Entity(
    tableName = "favorites",
    foreignKeys = [
        ForeignKey(
            entity = SchoolEntity::class,
            parentColumns = ["id"],
            childColumns = ["schoolId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class FavoriteEntity(
    @PrimaryKey val schoolId: String,
    val savedAt: Long
)

@Entity(
    tableName = "reviews",
    foreignKeys = [
        ForeignKey(
            entity = SchoolEntity::class,
            parentColumns = ["id"],
            childColumns = ["schoolId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("schoolId")]
)
data class ReviewEntity(
    @PrimaryKey val id: String,
    val schoolId: String,
    val authorName: String,
    val childLevelLabel: String,
    val comment: String,
    val rating: Int,
    val createdAt: Long
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = PROFILE_ID,
    val name: String,
    val email: String,
    val city: String
) {
    companion object {
        // The app has one parent profile, so it is always stored in the same row.
        const val PROFILE_ID = 1
    }
}

@Entity(tableName = "autism_levels")
data class AutismLevelEntity(
    @PrimaryKey val level: String,
    val position: Int,
    val subtitle: String,
    val description: String
)
