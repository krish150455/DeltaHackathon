package com.example.deltahackathon

import com.google.gson.JsonObject


data class ErrorResponse(
    val detail: String
)


data class LoginRequest(
    val id_token: String
)

data class LoginResponse(
    val token: String,
    val username: String,
    val id: Int
)

data class DeviceRequest(
    val fcm_token: String
)


data class TeamRequest(
    val name: String
)

data class TeamMemberRequest(
    val user_ids: List<Int>
)


data class ChannelRequest(
    val team_id: Int,
    val name: String
)

data class PMessageRequest(
    val receiver_id: Int,
    val message_type: String,
    val content: String? = null,
    val file_url: String? = null,
    val reply_message_id: Int? = null
)


data class CMessageRequest(
    val channel_id: Int,
    val message_type: String,
    val content: String? = null,
    val file_url: String? = null,
    val reply_message_id: Int? = null
)


data class MediaResponse(
    val file_url: String
)

data class PrivateTypingRequest(
    val receiver_id: Int
)

data class ReadRequest(
    val sender_id: Int
)

data class PinRequest(
    val message_id: Int
)

data class DeleteMessageRequest(
    val message_id: Int
)

data class StatusResponse(
    val user_id: Int,
    val is_online: Boolean
)

data class TypingResponse(
    val sender_id:Int,
    val time:Long
)

data class DeliveredResponse(
    val receiver_id:Int
)

data class ReadResponse(
    val reader_id:Int
)

data class DeleteResponse(
    val message_id:Int
)

data class PinResponse(
    val message_id:Int,
    val is_pinned:Boolean
)

data class TokenRequest(
    val channel_name: String,
    val uid: Int
)

data class TokenResponse(
    val token: String,
    val app_id: String
)
data class PEditRequest(
    val message_id: Int,
    val content: String
)

data class CEditRequest(
    val message_id: Int,
    val content: String
)