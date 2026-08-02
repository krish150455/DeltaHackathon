package com.example.deltahackathon


import io.agora.rtc2.IRtcEngineEventHandler
import io.agora.rtc2.RtcEngine

object AgoraStuff {

    var rtcEngine: RtcEngine? = null

    var localUid = 0

    var remoteUid = -1

    val rtcEventHandler = object : IRtcEngineEventHandler() {

        override fun onUserJoined(uid: Int, elapsed: Int) {
            remoteUid = uid
        }

        override fun onUserOffline(uid: Int, reason: Int) {
            remoteUid = -1
        }
    }
}