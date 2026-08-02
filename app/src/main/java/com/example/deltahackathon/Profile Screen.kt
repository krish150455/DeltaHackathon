package com.example.deltahackathon

import android.annotation.SuppressLint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun ProfileScreen(navController: NavController,viewmodel: DTeamsViewmodel){
    BoxWithConstraints(modifier= Modifier.fillMaxSize().background(color=Color.White)
        .padding(vertical=40.dp,horizontal=20.dp)) {
        val width = maxWidth
        val height = maxHeight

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

        val username by viewmodel.username.collectAsState()
        Column(modifier=Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally){
            Row(modifier=Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(color=Color(0xFF6264A7)),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically){
                Text(
                    text="D TEAMS",
                    fontSize = 30.sp,
                    color=Color.White
                )

            }

            Spacer(modifier=Modifier.height(0.2f*height))

            Column(modifier=Modifier.fillMaxWidth()){
                Text(
                    text="USERNAME: $username",//viewmodel replace
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6264A7)
                )
                Button(onClick={
                    viewmodel.logout=true
                },colors= ButtonDefaults.buttonColors(containerColor =Color(0xFF6264A7),
                    contentColor = Color.White)){
                    Text(
                        text="LOGOUT"
                    )
                }
            }
            Spacer(modifier=Modifier.height(0.6f*height))


            Row(modifier=Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                .background(color=Color(0xFF6264A7)),
                horizontalArrangement = Arrangement.spacedBy(29.dp), verticalAlignment = Alignment.CenterVertically){
                bottomItems.forEach {
                        stuff ->
                    IconButton(onClick = {
                        navController.navigate(stuff.route)
                    }) {
                        Icon(
                            imageVector = stuff.icon,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                }

            }
        }
    }
}

