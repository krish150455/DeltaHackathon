package com.example.deltahackathon
import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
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
fun CreateTeamScreen(navController: NavController, viewmodel: DTeamsViewmodel) {

    var teamName by remember { mutableStateOf("") }

    val selectedIds = remember {
        mutableStateListOf<Int>()
    }

    val users by viewmodel.UIUsers.collectAsState()

    LaunchedEffect(viewmodel.logoutDone) {
        if (viewmodel.logoutDone) {

            if (viewmodel.error) {
                viewmodel.authError = "Session expired. Login again."
                viewmodel.error = false
            }

            if (viewmodel.logout) {
                viewmodel.logout = false
            }

            viewmodel.logoutDone = false

            navController.navigate("login") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    LaunchedEffect(viewmodel.error, viewmodel.logout) {
        if (viewmodel.error || viewmodel.logout) {
            viewmodel.errorLogoutHandling()
        }
    }

    LaunchedEffect(viewmodel.teamDone) {
        if (viewmodel.teamDone) {
            viewmodel.teamDone = false

            navController.navigate("teams") {
                popUpTo("create team")
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 20.dp, vertical = 40.dp)
    ) {

        val height = maxHeight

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
                    text = "CREATE TEAM",
                    color = Color.White,
                    fontSize = 28.sp
                )

            }

            Spacer(Modifier.height(20.dp))

            OutlinedTextField(
                value = teamName,
                onValueChange = {
                    teamName = it
                },
                modifier = Modifier.fillMaxWidth(),
                label = {
                    Text("Team Name")
                },
                singleLine = true
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = "Select Members",
                color = Color(0xFF6264A7),
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )

            Spacer(Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {

                items(users) { user ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {

                                if (selectedIds.contains(user.id))
                                    selectedIds.remove(user.id)
                                else
                                    selectedIds.add(user.id)

                            }
                            .padding(vertical = 8.dp),

                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Text(
                            text = user.username,
                            modifier = Modifier.weight(1f),
                            fontSize = 18.sp
                        )

                        Checkbox(
                            checked = user.id in selectedIds,
                            onCheckedChange = {

                                if (selectedIds.contains(user.id))
                                    selectedIds.remove(user.id)
                                else
                                    selectedIds.add(user.id)

                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF6264A7),
                    contentColor = Color.White
                ),
                onClick = {

                    if (teamName.isNotBlank()) {
                        viewmodel.createTeam(
                            teamName,
                            selectedIds.toList()
                        )
                    }

                }
            ) {

                Text(
                    text = "CREATE TEAM",
                    fontSize = 18.sp
                )

            }

            Spacer(Modifier.height(20.dp))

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