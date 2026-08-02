package com.example.deltahackathon

import android.util.Log
import androidx.core.app.PendingIntentCompat.send
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import okhttp3.*

data class WebsocketResponse(
    val event: String,
    val data: JsonObject
)

data class WebsocketRequest(
    val event: String,
    val data: Any
)

const val WSURL = "ws://192.168.0.146:8000/ws"

class WebSocketManaging {

    private val client = OkHttpClient()
    private var socket: WebSocket? = null

    private val _events = MutableSharedFlow<WebsocketResponse>(
        replay = 1,
        extraBufferCapacity = 64
    )
    val events = _events.asSharedFlow()

    private val gson = Gson()

    fun connect(token: String) {
        if (socket != null) return
        val request = Request.Builder().url("$WSURL?token=$token").build()
        socket = client.newWebSocket(request, listener)
    }

    fun disconnect() {
        socket?.close(1000, "Disconnected")
        socket = null
    }

    private val listener = object : WebSocketListener() {

        override fun onOpen(webSocket: WebSocket, response: Response) {
            Log.d("WS", "Connected")
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            Log.d("WS", text)
            val response = gson.fromJson(text, WebsocketResponse::class.java)
            _events.tryEmit(response)
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            Log.d("WS", "Closed")
            socket = null
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            Log.d("WS", t.message ?: "Failure")
            socket = null
        }
    }


    fun sendTyping(receiverId: Int) {
        socket?.send(
            gson.toJson(
                WebsocketRequest(
                    event = "typing",
                    data = PrivateTypingRequest(receiver_id = receiverId)
                )
            )
        )
    }

    fun sendPMessage(request: PMessageRequest) {
        socket?.send(
            gson.toJson(
                WebsocketRequest(
                    event = "pmessage",
                    data = request
                )
            )
        )
    }

    fun sendCMessage(request: CMessageRequest) {
        socket?.send(
            gson.toJson(
                WebsocketRequest(
                    event = "cmessage",
                    data = request
                )
            )
        )
    }

    fun sendDelivered() {
        socket?.send(
            gson.toJson(
                WebsocketRequest(
                    event = "delivered",
                    data = emptyMap<String, Any>()
                )
            )
        )
    }

    fun sendRead(senderId: Int) {
        socket?.send(
            gson.toJson(
                WebsocketRequest(
                    event = "read",
                    data = ReadRequest(sender_id = senderId)
                )
            )
        )
    }

    fun sendPDelete(messageId: Int) {
        socket?.send(
            gson.toJson(
                WebsocketRequest(
                    event = "pdelete",
                    data = DeleteMessageRequest(message_id = messageId)
                )
            )
        )
    }

    fun sendCDelete(messageId: Int) {
        socket?.send(
            gson.toJson(
                WebsocketRequest(
                    event = "cdelete",
                    data = DeleteMessageRequest(message_id = messageId)
                )
            )
        )
    }

    fun sendPin(messageId: Int) {
        socket?.send(
            gson.toJson(
                WebsocketRequest(
                    event = "pin",
                    data = PinRequest(message_id = messageId)
                )
            )
        )
    }
    fun editPMessage(
        messageId: Int,
        content: String
    ) {

        socket?.send(
            gson.toJson(
            WebsocketRequest(

                event = "pedit",

                data = PEditRequest(
                    messageId,
                    content
                )

            )
            )
        )

    }
    fun editCMessage(
        messageId: Int,
        content: String
    ) {

        socket?.send( gson.toJson(

            WebsocketRequest(

                event = "cedit",

                data = CEditRequest(
                    messageId,
                    content
                )
            )
            )

        )

    }
}