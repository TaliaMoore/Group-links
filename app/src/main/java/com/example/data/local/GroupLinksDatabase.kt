package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [GroupLinkEntity::class],
    version = 1,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class GroupLinksDatabase : RoomDatabase() {
    abstract fun groupLinkDao(): GroupLinkDao

    companion object {
        @Volatile
        private var instance: GroupLinksDatabase? = null

        fun getInstance(context: Context): GroupLinksDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    GroupLinksDatabase::class.java,
                    "group_links.db",
                ).build().also { instance = it }
            }
    }
}
