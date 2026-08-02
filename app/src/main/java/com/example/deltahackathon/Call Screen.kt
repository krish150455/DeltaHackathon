package com.example.deltahackathon
import android.view.SurfaceView

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding

import androidx.compose.material3.Button
import androidx.compose.material3.Text

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

import androidx.compose.ui.viewinterop.AndroidView

import io.agora.rtc2.video.VideoCanvas

@Composable
fun VideoCallScreen(viewModel: DTeamsViewmodel, channelName: String) {

    val context = LocalContext.current
    val myId by viewModel.id.collectAsState()

    LaunchedEffect(Unit) { viewModel.getRTCToken(channelName) }

    LaunchedEffect(viewModel.rtcToken) { if (viewModel.rtcToken.isNotEmpty()) { viewModel.initializeAgora(context); viewModel.joinChannel(channelName) } }

    DisposableEffect(Unit) { onDispose { viewModel.destroyAgora() } }

    Column(Modifier.fillMaxSize().padding(12.dp)) {

        Text(if (viewModel.remoteJoined) "Connected" else "Waiting for other user...")

        Spacer(Modifier.height(10.dp))

        Box(Modifier.fillMaxWidth().weight(1f)) {

            if (viewModel.remoteJoined) {

                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { ctx -> SurfaceView(ctx).apply { AgoraStuff.rtcEngine?.setupRemoteVideo(VideoCanvas(this, VideoCanvas.RENDER_MODE_HIDDEN, AgoraStuff.remoteUid)) } }
                )

            } else {

                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Waiting for remote user...") }

            }
        }

        Spacer(Modifier.height(10.dp))

        Box(Modifier.fillMaxWidth().height(180.dp)) {

            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { ctx -> SurfaceView(ctx).apply { AgoraStuff.rtcEngine?.setupLocalVideo(VideoCanvas(this, VideoCanvas.RENDER_MODE_HIDDEN, myId)) } }
            )

        }

        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {

            Button(onClick = { viewModel.toggleMute() }) { Text(if (viewModel.micMuted) "Unmute" else "Mute") }

            Button(onClick = { viewModel.toggleVideo() }) { Text(if (viewModel.videoEnabled) "Video Off" else "Video On") }

            Button(onClick = { viewModel.switchCamera() }) { Text("Switch") }

            Button(onClick = { viewModel.leaveChannel() }) { Text("Leave") }
        }
    }
}