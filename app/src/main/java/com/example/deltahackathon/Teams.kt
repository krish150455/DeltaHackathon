package com.example.deltahackathon

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
fun TeamsScreen(navController: NavController, viewmodel: DTeamsViewmodel) {

    val teams by viewmodel.UITeams.collectAsState()

    LaunchedEffect(Unit) {
        viewmodel.syncTeams()
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(vertical = 40.dp, horizontal = 20.dp)
    ) {

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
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
                    text = "TEAMS",
                    fontSize = 30.sp,
                    color = Color.White,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = 20.dp)
            ) {

                if (teams.isEmpty()) {

                    Text(
                        text = "No Teams.\nCreate one using the + button.",
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.Gray,
                        fontSize = 20.sp
                    )

                } else {

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        items(teams) { team ->

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewmodel.updateCurrentTeam(team.id)
                                        viewmodel.syncChannels(team.id)
                                        navController.navigate("channels")
                                    }
                            ) {

                                Text(
                                    text = team.name,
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
                        navController.navigate("createTeam")
                    }
                ) {

                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        tint = Color.White
                    )

                }

            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF6264A7)),
                horizontalArrangement = Arrangement.spacedBy(29.dp),
                verticalAlignment = Alignment.CenterVertically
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