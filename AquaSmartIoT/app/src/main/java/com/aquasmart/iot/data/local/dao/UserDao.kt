package com.aquasmart.iot.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.aquasmart.iot.data.local.entities.UserEntity

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity)

    @Update
    suspend fun updateUser(user: UserEntity)

    @Delete
    suspend fun deleteUser(user: UserEntity)

    @Query("SELECT * FROM users LIMIT 1")
    fun getUser(): LiveData<UserEntity?>

    @Query("SELECT * FROM users LIMIT 1")
    suspend fun getUserSync(): UserEntity?

    @Query("DELETE FROM users")
    suspend fun clearAll()
}
