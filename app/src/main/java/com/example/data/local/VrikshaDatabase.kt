package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.CommunityPostEntity
import com.example.data.model.GrowthLogEntity
import com.example.data.model.PostCommentEntity
import com.example.data.model.UserAccountEntity
import com.example.data.model.UserPlantEntity
import com.example.data.model.WateringLogEntity

@Database(
    entities = [
        UserAccountEntity::class,
        UserPlantEntity::class,
        WateringLogEntity::class,
        GrowthLogEntity::class,
        CommunityPostEntity::class,
        PostCommentEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class VrikshaDatabase : RoomDatabase() {
    abstract fun vrikshaDao(): VrikshaDao

    companion object {
        @Volatile
        private var INSTANCE: VrikshaDatabase? = null

        fun getInstance(context: Context): VrikshaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    VrikshaDatabase::class.java,
                    "vriksha_care_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
