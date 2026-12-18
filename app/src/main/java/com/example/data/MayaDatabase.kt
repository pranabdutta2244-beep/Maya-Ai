package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val isUser: Boolean,
    val text: String,
    val actionBadge: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val detail: String,
    val source: String = "manual", // manual | auto
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "touch_scripts")
data class TouchScriptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String, // sawaal | video prompt | image prompt | automation | whatsapp
    val stepCount: Int,
    val isBuiltIn: Boolean = false,
    val stepsJson: String,
    val description: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val body: String,
    val moodEmoji: String = "",
    val aiNote: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "auto_reply_rules")
data class AutoReplyRuleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val triggerKeyword: String,
    val replyTemplate: String,
    val isEnabled: Boolean = true
)

@Entity(tableName = "auto_reply_logs")
data class AutoReplyLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val appName: String,
    val sender: String,
    val incomingText: String,
    val replySent: String,
    val status: String, // SENT | LOGGED | MANUAL_READY
    val timestamp: Long = System.currentTimeMillis()
)

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC, id ASC")
    fun observeMessages(): Flow<List<ChatMessageEntity>>

    @Query("SELECT * FROM chat_messages")
    suspend fun getAll(): List<ChatMessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(message: ChatMessageEntity): Long

    @Update
    suspend fun update(message: ChatMessageEntity)

    @Query("DELETE FROM chat_messages")
    suspend fun clearAll()
}

@Dao
interface MemoryDao {
    @Query("SELECT * FROM memories ORDER BY timestamp DESC")
    fun observeMemories(): Flow<List<MemoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(memory: MemoryEntity): Long

    @Query("DELETE FROM memories WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM memories WHERE detail = :detail")
    suspend fun countByDetail(detail: String): Int
}

@Dao
interface TouchScriptDao {
    @Query("SELECT * FROM touch_scripts ORDER BY isBuiltIn DESC, timestamp DESC")
    fun observeScripts(): Flow<List<TouchScriptEntity>>

    @Query("SELECT * FROM touch_scripts WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TouchScriptEntity?

    @Query("SELECT COUNT(*) FROM touch_scripts")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(script: TouchScriptEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(scripts: List<TouchScriptEntity>)

    @Update
    suspend fun update(script: TouchScriptEntity)

    @Query("DELETE FROM touch_scripts WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY timestamp DESC")
    fun observeEntries(): Flow<List<JournalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: JournalEntryEntity): Long

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface AutoReplyDao {
    @Query("SELECT * FROM auto_reply_rules ORDER BY id DESC")
    fun observeRules(): Flow<List<AutoReplyRuleEntity>>

    @Query("SELECT * FROM auto_reply_rules")
    suspend fun getAllRules(): List<AutoReplyRuleEntity>

    @Query("SELECT * FROM auto_reply_rules WHERE isEnabled = 1")
    suspend fun getEnabledRules(): List<AutoReplyRuleEntity>

    @Query("SELECT COUNT(*) FROM auto_reply_rules")
    suspend fun rulesCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: AutoReplyRuleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<AutoReplyRuleEntity>)

    @Update
    suspend fun updateRule(rule: AutoReplyRuleEntity)

    @Query("DELETE FROM auto_reply_rules WHERE id = :id")
    suspend fun deleteRule(id: Long)

    @Query("SELECT * FROM auto_reply_logs ORDER BY timestamp DESC LIMIT 100")
    fun observeLogs(): Flow<List<AutoReplyLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: AutoReplyLogEntity): Long

    @Query("DELETE FROM auto_reply_logs")
    suspend fun clearLogs()
}

@Database(
    entities = [
        ChatMessageEntity::class,
        MemoryEntity::class,
        TouchScriptEntity::class,
        JournalEntryEntity::class,
        AutoReplyRuleEntity::class,
        AutoReplyLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MayaDatabase : RoomDatabase() {
    abstract fun chatDao(): ChatDao
    abstract fun memoryDao(): MemoryDao
    abstract fun touchScriptDao(): TouchScriptDao
    abstract fun journalDao(): JournalDao
    abstract fun autoReplyDao(): AutoReplyDao

    companion object {
        @Volatile
        private var INSTANCE: MayaDatabase? = null

        fun getInstance(context: Context): MayaDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MayaDatabase::class.java,
                    "maya_assistant.db"
                ).build().also { INSTANCE = it }
            }
    }
}
