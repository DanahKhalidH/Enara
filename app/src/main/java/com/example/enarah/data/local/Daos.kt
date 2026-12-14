package com.example.enarah.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolDao {
    @Query("SELECT * FROM schools ORDER BY position ASC")
    fun observeAll(): Flow<List<SchoolEntity>>

    @Query("SELECT * FROM schools WHERE id = :schoolId LIMIT 1")
    fun observeById(schoolId: String): Flow<SchoolEntity?>

    @Query("SELECT * FROM schools WHERE id = :schoolId LIMIT 1")
    suspend fun getById(schoolId: String): SchoolEntity?

    @Query("SELECT COUNT(*) FROM schools")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(schools: List<SchoolEntity>)

    @Update
    suspend fun update(school: SchoolEntity)
}

@Dao
interface FavoriteDao {
    @Query("SELECT schoolId FROM favorites")
    fun observeFavoriteIds(): Flow<List<String>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE schoolId = :schoolId)")
    suspend fun isFavorite(schoolId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(favorite: FavoriteEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(favorites: List<FavoriteEntity>)

    @Query("DELETE FROM favorites WHERE schoolId = :schoolId")
    suspend fun delete(schoolId: String)
}

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews WHERE schoolId = :schoolId ORDER BY createdAt ASC")
    fun observeForSchool(schoolId: String): Flow<List<ReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(review: ReviewEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reviews: List<ReviewEntity>)
}

@Dao
interface UserProfileDao {
    // The app keeps one profile row (id = 1, see UserProfileEntity.PROFILE_ID).
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observe(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun get(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(profile: UserProfileEntity)
}

@Dao
interface AutismLevelDao {
    @Query("SELECT * FROM autism_levels ORDER BY position ASC")
    fun observeAll(): Flow<List<AutismLevelEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(levels: List<AutismLevelEntity>)
}
