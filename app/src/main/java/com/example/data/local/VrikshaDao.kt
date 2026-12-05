package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.CommunityPostEntity
import com.example.data.model.GrowthLogEntity
import com.example.data.model.PostCommentEntity
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserPlantEntity
import com.example.data.model.WateringLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface VrikshaDao {

    // Accounts
    @Query("SELECT * FROM user_accounts ORDER BY createdAt ASC")
    fun observeAccounts(): Flow<List<UserAccountEntity>>

    @Query("SELECT * FROM user_accounts WHERE id = :id LIMIT 1")
    fun observeAccountById(id: String): Flow<UserAccountEntity?>

    @Query("SELECT COUNT(*) FROM user_accounts")
    suspend fun getAccountCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: UserAccountEntity)

    // User Plant Collection
    @Query("SELECT * FROM user_plants WHERE ownerId = :ownerId ORDER BY createdAt DESC")
    fun observeUserPlants(ownerId: String): Flow<List<UserPlantEntity>>

    @Query("SELECT COUNT(*) FROM user_plants WHERE ownerId = :ownerId")
    suspend fun getUserPlantCount(ownerId: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserPlant(plant: UserPlantEntity): Long

    @Update
    suspend fun updateUserPlant(plant: UserPlantEntity)

    @Query("UPDATE user_plants SET lastWateredEpochDay = :epochDay WHERE id = :plantId")
    suspend fun updateLastWatered(plantId: Int, epochDay: Long)

    @Query("DELETE FROM user_plants WHERE id = :plantId")
    suspend fun deleteUserPlant(plantId: Int)

    // Watering Calendar Logs
    @Query("SELECT * FROM watering_logs WHERE ownerId = :ownerId ORDER BY epochDay DESC, createdAt DESC")
    fun observeWateringLogs(ownerId: String): Flow<List<WateringLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWateringLog(log: WateringLogEntity)

    @Query("SELECT COUNT(*) FROM watering_logs WHERE ownerId = :ownerId AND plantId = :plantId AND epochDay = :epochDay AND status = :status")
    suspend fun countWateringLogForDay(ownerId: String, plantId: Int, epochDay: Long, status: String): Int

    // Growth Tracker Logs
    @Query("SELECT * FROM growth_logs WHERE ownerId = :ownerId ORDER BY dateEpochDay ASC, createdAt ASC")
    fun observeAllGrowthLogs(ownerId: String): Flow<List<GrowthLogEntity>>

    @Query("SELECT * FROM growth_logs WHERE plantId = :plantId ORDER BY dateEpochDay ASC, createdAt ASC")
    fun observeGrowthLogsForPlant(plantId: Int): Flow<List<GrowthLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrowthLog(log: GrowthLogEntity)

    @Query("DELETE FROM growth_logs WHERE id = :logId")
    suspend fun deleteGrowthLog(logId: Int)

    // Community Gardening Video Posts
    @Query("SELECT * FROM community_posts ORDER BY createdAt DESC")
    fun observeCommunityPosts(): Flow<List<CommunityPostEntity>>

    @Query("SELECT COUNT(*) FROM community_posts")
    suspend fun getCommunityPostCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunityPost(post: CommunityPostEntity): Long

    @Query("UPDATE community_posts SET isLikedByMe = :liked, likesCount = :newCount WHERE id = :postId")
    suspend fun updatePostLike(postId: Int, liked: Boolean, newCount: Int)

    @Query("UPDATE community_posts SET isRepostedByMe = :reposted, repostsCount = :newCount, repostedByName = :repostedBy WHERE id = :postId")
    suspend fun updatePostRepost(postId: Int, reposted: Boolean, newCount: Int, repostedBy: String?)

    @Query("UPDATE community_posts SET commentsCount = commentsCount + 1 WHERE id = :postId")
    suspend fun incrementPostCommentCount(postId: Int)

    // Comments
    @Query("SELECT * FROM post_comments WHERE postId = :postId ORDER BY createdAt ASC")
    fun observeCommentsForPost(postId: Int): Flow<List<PostCommentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: PostCommentEntity)
}
