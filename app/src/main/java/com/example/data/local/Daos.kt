package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DonorDao {
  @Query("SELECT * FROM donors ORDER BY isAvailable DESC, updatedAt DESC")
  fun getAllDonors(): Flow<List<DonorEntity>>

  @Query("SELECT * FROM donors WHERE id = :id LIMIT 1")
  fun observeDonorById(id: String): Flow<DonorEntity?>

  @Query("SELECT * FROM donors WHERE id = :id LIMIT 1")
  suspend fun getDonorById(id: String): DonorEntity?

  @Query("SELECT COUNT(*) FROM donors")
  suspend fun getDonorCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDonor(donor: DonorEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAll(donors: List<DonorEntity>)

  @Query("UPDATE donors SET isAvailable = :isAvailable, updatedAt = :updatedAt WHERE id = :id")
  suspend fun updateAvailability(id: String, isAvailable: Boolean, updatedAt: Long)
}

@Dao
interface BloodRequestDao {
  @Query("SELECT * FROM blood_requests ORDER BY isFulfilled ASC, createdAt DESC")
  fun getAllRequests(): Flow<List<BloodRequestEntity>>

  @Query("SELECT * FROM blood_requests WHERE id = :id LIMIT 1")
  suspend fun getRequestById(id: String): BloodRequestEntity?

  @Query("SELECT COUNT(*) FROM blood_requests")
  suspend fun getRequestCount(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertRequest(request: BloodRequestEntity)

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertAll(requests: List<BloodRequestEntity>)

  @Query("UPDATE blood_requests SET isFulfilled = 1 WHERE id = :id")
  suspend fun markFulfilled(id: String)
}
