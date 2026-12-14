package com.example.enarah.data

import androidx.room.withTransaction
import com.example.enarah.data.local.AutismLevelEntity
import com.example.enarah.data.local.EnarahDatabase
import com.example.enarah.data.local.FavoriteEntity
import com.example.enarah.data.local.ReviewEntity
import com.example.enarah.data.local.SchoolEntity
import com.example.enarah.data.local.UserProfileEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.Locale
import java.util.UUID

// Single place where the ViewModels read and write data. It talks to the Room database.
class EnarahRepository(private val database: EnarahDatabase) {

    private val schoolDao = database.schoolDao()
    private val favoriteDao = database.favoriteDao()
    private val reviewDao = database.reviewDao()
    private val userProfileDao = database.userProfileDao()
    private val autismLevelDao = database.autismLevelDao()

    // All schools, with isFavorite taken from the favorites table.
    val schools: Flow<List<School>> = combine(
        schoolDao.observeAll(),
        favoriteDao.observeFavoriteIds()
    ) { schoolEntities, favoriteIds ->
        val favoriteSet = favoriteIds.toSet()
        schoolEntities.map { it.toSchool(isFavorite = it.id in favoriteSet) }
    }

    val favoriteSchools: Flow<List<School>> = schools.map { list -> list.filter { it.isFavorite } }

    val autismLevels: Flow<List<AutismLevelInfo>> = autismLevelDao.observeAll().map { levels ->
        levels.map { AutismLevelInfo(level = it.level, subtitle = it.subtitle, description = it.description) }
    }

    val userProfile: Flow<UserProfile?> = userProfileDao.observe().map { it?.toUserProfile() }

    fun school(schoolId: String): Flow<School?> = combine(
        schoolDao.observeById(schoolId),
        favoriteDao.observeFavoriteIds()
    ) { entity, favoriteIds ->
        entity?.let { it.toSchool(isFavorite = it.id in favoriteIds) }
    }

    fun reviews(schoolId: String): Flow<List<ParentReview>> =
        reviewDao.observeForSchool(schoolId).map { reviews -> reviews.map { it.toParentReview() } }

    suspend fun getUserProfile(): UserProfile? = userProfileDao.get()?.toUserProfile()

    suspend fun saveUserProfile(name: String, email: String, city: String) {
        userProfileDao.upsert(UserProfileEntity(name = name, email = email, city = city))
    }

    suspend fun toggleFavorite(schoolId: String) {
        if (favoriteDao.isFavorite(schoolId)) {
            favoriteDao.delete(schoolId)
        } else {
            favoriteDao.insert(FavoriteEntity(schoolId = schoolId, savedAt = System.currentTimeMillis()))
        }
    }

    // Saves a new review and updates the school's review count and average rating.
    suspend fun addReview(
        schoolId: String,
        authorName: String,
        childLevelLabel: String,
        comment: String,
        rating: Int
    ) {
        database.withTransaction {
            reviewDao.insert(
                ReviewEntity(
                    id = UUID.randomUUID().toString(),
                    schoolId = schoolId,
                    authorName = authorName,
                    childLevelLabel = childLevelLabel,
                    comment = comment,
                    rating = rating,
                    createdAt = System.currentTimeMillis()
                )
            )
            val school = schoolDao.getById(schoolId)
            if (school != null) {
                val oldRating = school.rating.toDoubleOrNull() ?: rating.toDouble()
                val newCount = school.reviewCount + 1
                val newRating = (oldRating * school.reviewCount + rating) / newCount
                schoolDao.update(
                    school.copy(
                        rating = String.format(Locale.US, "%.1f", newRating),
                        reviewCount = newCount
                    )
                )
            }
        }
    }

    // Fills the database with the starting data the first time the app runs.
    suspend fun seedIfEmpty() {
        if (schoolDao.count() > 0) return
        database.withTransaction {
            schoolDao.insertAll(
                SampleData.schools.mapIndexed { index, school -> school.toEntity(position = index) }
            )
            favoriteDao.insertAll(
                SampleData.schools.filter { it.isFavorite }.mapIndexed { index, school ->
                    FavoriteEntity(schoolId = school.id, savedAt = index.toLong())
                }
            )
            reviewDao.insertAll(
                SampleData.reviews.mapIndexed { index, review ->
                    ReviewEntity(
                        id = review.id,
                        schoolId = review.schoolId,
                        authorName = review.authorName,
                        childLevelLabel = review.childLevelLabel,
                        comment = review.comment,
                        rating = review.rating,
                        createdAt = index.toLong()
                    )
                }
            )
            autismLevelDao.insertAll(
                SampleData.autismLevels.mapIndexed { index, info ->
                    AutismLevelEntity(
                        level = info.level,
                        position = index,
                        subtitle = info.subtitle,
                        description = info.description
                    )
                }
            )
        }
    }
}

private fun SchoolEntity.toSchool(isFavorite: Boolean) = School(
    id = id,
    initials = initials,
    name = name,
    city = city,
    type = type,
    rating = rating,
    reviewCount = reviewCount,
    levels = levels,
    tagline = tagline,
    services = services,
    specialists = specialists,
    phone = phone,
    whatsapp = whatsapp,
    email = email,
    isFavorite = isFavorite,
    latitude = latitude,
    longitude = longitude
)

private fun School.toEntity(position: Int) = SchoolEntity(
    id = id,
    position = position,
    initials = initials,
    name = name,
    city = city,
    type = type,
    rating = rating,
    reviewCount = reviewCount,
    levels = levels,
    tagline = tagline,
    services = services,
    specialists = specialists,
    phone = phone,
    whatsapp = whatsapp,
    email = email,
    latitude = latitude,
    longitude = longitude
)

private fun ReviewEntity.toParentReview() = ParentReview(
    id = id,
    schoolId = schoolId,
    authorName = authorName,
    childLevelLabel = childLevelLabel,
    comment = comment,
    rating = rating
)

private fun UserProfileEntity.toUserProfile() = UserProfile(name = name, email = email, city = city)
