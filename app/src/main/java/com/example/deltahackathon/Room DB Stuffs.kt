package com.example.deltahackathon

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "Users")
data class User(
    @PrimaryKey
    val id:Int,
    val username:String,
    val email:String,
    var is_online:Boolean
)

@Entity(tableName = "Teams")
data class Team(
    @PrimaryKey
    val id:Int,
    val name:String
)

@Entity(tableName = "Channels")
data class Channel(
    @PrimaryKey
    val id:Int,
    val team_id:Int,
    val name:String
)

@Entity(tableName = "TeamMembers", primaryKeys = ["team_id","user_id"])
data class TeamMember(
    val team_id:Int,
    val user_id:Int
)

@Entity(tableName = "PrivateMessages")
data class PrivateMessage(
    @PrimaryKey
    val id:Int,
    val sender_id:Int,
    val receiver_id:Int,
    val message_type:String,
    val content:String?=null,
    val file_url:String?=null,
    val reply_message_id:Int?=null,
    val created_at:String,
    var status:String,
    var is_deleted:Boolean
)

@Entity(tableName = "ChannelMessages")
data class ChannelMessage(
    @PrimaryKey
    val id:Int,
    val sender_id:Int,
    val channel_id:Int,
    val message_type:String,
    val content:String?=null,
    val file_url:String?=null,
    val reply_message_id:Int?=null,
    val created_at:String,
    var status:String,
    var is_deleted:Boolean,
    var is_pinned:Boolean
)

data class PMessageWithReply(
    @Embedded(prefix="msg_")
    val message:PrivateMessage,

    @Embedded(prefix="reply_")
    val reply:PrivateMessage?
)

data class CMessageWithReply(
    @Embedded(prefix="sender_")
    val user:User,

    @Embedded(prefix="msg_")
    val message:ChannelMessage,

    @Embedded(prefix="reply_msg_")
    val replyMessage:ChannelMessage?,

    @Embedded(prefix="reply_user_")
    val replySender:User?
)

@Dao
interface UsersDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<User>) //call this at beginning

    @Query("SELECT * FROM Users WHERE id!=:id ORDER BY username")
    fun getUsers(id: Int): Flow<List<User>> //call this at chat screen

    @Query("SELECT * FROM Users WHERE id=:id")
    fun getUser(id: Int): Flow<User> //to individual chat screen

    @Query("UPDATE Users SET is_online=:isOnline WHERE id=:id")
    suspend fun updateStatus(id: Int, isOnline: Boolean) //websocket

}

@Dao
interface TeamsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeams(teams: List<Team>) //on teams screen with fab

    @Query("SELECT * FROM Teams ORDER BY name")
    fun getTeams(): Flow<List<Team>>//on teams screen

    @Query("DELETE FROM Teams")
    suspend fun clear()

}

@Dao
interface ChannelsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<Channel>) //

    @Query("SELECT * FROM Channels WHERE team_id=:teamId ORDER BY name")
    fun getChannels(teamId: Int): Flow<List<Channel>>

    @Query("SELECT * FROM Channels WHERE id=:id")
    fun getChannel(id: Int): Flow<Channel>

    @Query("DELETE FROM Channels")
    suspend fun clear()

}

@Dao
interface TeamMembersDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMembers(members: List<TeamMember>)

    @Query("SELECT * FROM TeamMembers WHERE team_id=:teamId")
    fun getMembers(teamId: Int): Flow<List<TeamMember>>

    @Query("""SELECT * FROM Users WHERE id NOT IN (SELECT user_id FROM TeamMembers WHERE team_id=:teamId)ORDER BY username""")
    fun getNonMembers(teamId: Int): Flow<List<User>>

    @Query("DELETE FROM TeamMembers WHERE team_id=:teamId")
    suspend fun clearMembers(teamId: Int)

}

@Dao
interface PrivateMessagesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<PrivateMessage>)

    @Query("""
        SELECT
        m.id AS msg_id,
        m.sender_id AS msg_sender_id,
        m.receiver_id AS msg_receiver_id,
        m.message_type AS msg_message_type,
        m.content AS msg_content,
        m.file_url AS msg_file_url,
        m.reply_message_id AS msg_reply_message_id,
        m.created_at AS msg_created_at,
        m.status AS msg_status,
        m.is_deleted AS msg_is_deleted,

        r.id AS reply_id,
        r.sender_id AS reply_sender_id,
        r.receiver_id AS reply_receiver_id,
        r.message_type AS reply_message_type,
        r.content AS reply_content,
        r.file_url AS reply_file_url,
        r.reply_message_id AS reply_reply_message_id,
        r.created_at AS reply_created_at,
        r.status AS reply_status,
        r.is_deleted AS reply_is_deleted

        FROM PrivateMessages m
        LEFT JOIN PrivateMessages r
        ON m.reply_message_id=r.id

        WHERE (m.sender_id=:id1 AND m.receiver_id=:id2)
        OR (m.sender_id=:id2 AND m.receiver_id=:id1)

        ORDER BY m.created_at DESC
    """)
    fun getMessages(id1:Int,id2:Int):Flow<List<PMessageWithReply>>

    @Query("UPDATE PrivateMessages SET status='delivered' WHERE receiver_id=:receiverId AND sender_id=:senderId AND status='sent'")
    suspend fun updateDelivered(receiverId:Int,senderId:Int)

    @Query("UPDATE PrivateMessages SET status='read' WHERE receiver_id=:receiverId AND sender_id=:senderId AND status='delivered'")
    suspend fun updateRead(receiverId:Int,senderId:Int)

    @Query("UPDATE PrivateMessages SET is_deleted=1 WHERE id=:messageId")
    suspend fun deleteMessage(messageId:Int)

    @Query("DELETE FROM PrivateMessages")
    suspend fun clear()

    @Query("""UPDATE PrivateMessages SET content=:content WHERE id=:messageId""")
    suspend fun editMessage(messageId: Int, content: String)
}

@Dao
interface ChannelMessagesDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<ChannelMessage>)

    @Query("""
        SELECT

        u.id AS sender_id,
        u.username AS sender_username,
        u.email AS sender_email,
        u.is_online AS sender_is_online,

        m.id AS msg_id,
        m.sender_id AS msg_sender_id,
        m.channel_id AS msg_channel_id,
        m.message_type AS msg_message_type,
        m.content AS msg_content,
        m.file_url AS msg_file_url,
        m.reply_message_id AS msg_reply_message_id,
        m.created_at AS msg_created_at,
        m.status AS msg_status,
        m.is_deleted AS msg_is_deleted,
        m.is_pinned AS msg_is_pinned,

        r.id AS reply_msg_id,
        r.sender_id AS reply_msg_sender_id,
        r.channel_id AS reply_msg_channel_id,
        r.message_type AS reply_msg_message_type,
        r.content AS reply_msg_content,
        r.file_url AS reply_msg_file_url,
        r.reply_message_id AS reply_msg_reply_message_id,
        r.created_at AS reply_msg_created_at,
        r.status AS reply_msg_status,
        r.is_deleted AS reply_msg_is_deleted,
        r.is_pinned AS reply_msg_is_pinned,

        ru.id AS reply_user_id,
        ru.username AS reply_user_username,
        ru.email AS reply_user_email,
        ru.is_online AS reply_user_is_online

        FROM ChannelMessages m
        INNER JOIN Users u ON u.id=m.sender_id
        LEFT JOIN ChannelMessages r ON m.reply_message_id=r.id
        LEFT JOIN Users ru ON ru.id=r.sender_id

        WHERE m.channel_id=:channelId

        ORDER BY m.created_at DESC
    """)
    fun getMessages(channelId:Int): Flow<List<CMessageWithReply>>

    @Query("UPDATE ChannelMessages SET is_deleted=1 WHERE id=:messageId")
    suspend fun deleteMessage(messageId:Int)

    @Query("UPDATE ChannelMessages SET is_pinned=:isPinned WHERE id=:messageId")
    suspend fun updatePinned(messageId:Int,isPinned:Boolean)

    @Query("DELETE FROM ChannelMessages")
    suspend fun clear()

    @Query("""UPDATE ChannelMessages SET content=:content WHERE id=:messageId""")
    suspend fun editMessage(messageId: Int, content: String)
}

@Database(entities = [User::class, Team::class, Channel::class,TeamMember::class, PrivateMessage::class, ChannelMessage::class], version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usersDao(): UsersDao

    abstract fun teamsDao(): TeamsDao

    abstract fun channelsDao(): ChannelsDao

    abstract fun teamMembersDao(): TeamMembersDao

    abstract fun privateMessagesDao(): PrivateMessagesDao

    abstract fun channelMessagesDao(): ChannelMessagesDao
}