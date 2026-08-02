package com.example.deltahackathon

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun ChannelsScreen(navController: NavController, viewmodel: DTeamsViewmodel) {

    val channels by viewmodel.UIChannels.collectAsState()
    var showDialog by remember { mutableStateOf(false) }
    var channelName by remember { mutableStateOf("") }


    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 20.dp, vertical = 40.dp)
    ) {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF6264A7)),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "CHANNELS",
                    color = Color.White,
                    fontSize = 28.sp
                )

            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 20.dp)
            ) {

                if (channels.isEmpty()) {

                    Text(
                        text = "No Channels.\nCreate one using the + button.",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.Gray,
                        fontSize = 18.sp
                    )

                } else {

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        items(channels) { channel ->

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewmodel.updateCurrentChannel(channel.id)
                                        viewmodel.syncChannelMessages(channel.id)
                                        navController.navigate("channelChat")
                                    }
                            ) {

                                Text(
                                    text = channel.name,
                                    modifier = Modifier.padding(18.dp),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )

                            }

                        }

                    }

                }

                FloatingActionButton(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(16.dp),
                    containerColor = Color(0xFF6264A7),
                    onClick = {
                        showDialog = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White
                    )
                }

                if (showDialog) {

                    AlertDialog(
                        onDismissRequest = {
                            showDialog = false
                        },

                        title = {
                            Text("Create Channel")
                        },

                        text = {
                            OutlinedTextField(
                                value = channelName,
                                onValueChange = {
                                    channelName = it
                                },
                                label = {
                                    Text("Channel Name")
                                },
                                singleLine = true
                            )
                        },

                        confirmButton = {

                            Button(
                                onClick = {

                                    if (channelName.isNotBlank()) {
                                        viewmodel.createChannel(channelName)
                                    }

                                    channelName = ""
                                    showDialog = false
                                }
                            ) {
                                Text("CREATE")
                            }

                        },

                        dismissButton = {

                            Button(
                                onClick = {
                                    channelName = ""
                                    showDialog = false
                                }
                            ) {
                                Text("CANCEL")
                            }

                        }
                    )

                }

            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF6264A7)),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                bottomItems.forEach { item ->

                    IconButton(
                        onClick = {
                            navController.navigate(item.route)
                        }
                    ) {

                        Icon(
                            imageVector = item.icon,
                            contentDescription = null,
                            tint = Color.White
                        )

                    }

                }

            }

        }

    }

}