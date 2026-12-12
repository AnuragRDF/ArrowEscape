package com.arrowescape.tapsolve

import android.content.Context
import androidx.room.*

@Entity(tableName="state") data class Entry(@PrimaryKey val key:String,val value:String)
@Dao interface StateDao { @Query("SELECT * FROM state") suspend fun all():List<Entry>; @Insert(onConflict=OnConflictStrategy.REPLACE) suspend fun put(entries:List<Entry>) }
@Database(entities=[Entry::class],version=1,exportSchema=false) abstract class GameDatabase:RoomDatabase(){ abstract fun state():StateDao; companion object { fun open(c:Context)=Room.databaseBuilder(c.applicationContext,GameDatabase::class.java,"arrow.db").build() } }
