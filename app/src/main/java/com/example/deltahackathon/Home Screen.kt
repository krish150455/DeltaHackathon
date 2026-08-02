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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.messaging.FirebaseMessaging

data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

val bottomItems = listOf(
    BottomNavItem(
        route = "home",
        title = "Home",
        icon = Icons.Rounded.Home
    ),
    BottomNavItem(
        route = "teams",
        title = "Teams",
        icon = Icons.Rounded.Groups
    ),
    BottomNavItem(
        route = "messages",
        title = "Messages",
        icon = Icons.Rounded.Chat
    ),
    BottomNavItem(
        route = "calendar",
        title = "Calendar",
        icon = Icons.Rounded.CalendarMonth
    ),
    BottomNavItem(
        route = "profile",
        title = "Profile",
        icon = Icons.Rounded.AccountCircle
    )
)

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun HomeScreen(navController: NavController,viewmodel: DTeamsViewmodel){
    BoxWithConstraints(modifier= Modifier.fillMaxSize().background(color=Color.White)
        .padding(vertical=40.dp,horizontal=20.dp)) {
        val width = maxWidth
        val height = maxHeight
        LaunchedEffect(Unit) {
            FirebaseMessaging.getInstance().token
                .addOnSuccessListener { token ->
                    viewmodel.sendFCM(token)
                }
                .addOnFailureListener {
                    it.printStackTrace()
                }
        }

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
                navController.navigate("Login") {
                    popUpTo(0) { inclusive = true }
                }
            }
        }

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

            Spacer(modifier=Modifier.height(0.85f*height))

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

