package com.example.deltahackathon

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.deltahackathon.ui.theme.DeltaHackathonTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DeltaHackathonTheme {
                val navController = rememberNavController()
                val viewmodel: DTeamsViewmodel = viewModel()
                NavHost(navController=navController, startDestination = "login"){
                    composable("login"){
                        LoginScreen(navController,viewmodel)
                    }
                    composable("home"){
                        HomeScreen(navController,viewmodel)
                    }
                    composable("profile"){
                        ProfileScreen(navController,viewmodel)
                    }
                    composable("teams"){
                        TeamsScreen(navController,viewmodel)
                    }
                    composable("createTeam"){
                        CreateTeamScreen(navController,viewmodel)
                    }
                    composable("channels"){
                        ChannelsScreen(navController,viewmodel)
                    }
                    composable("channelChat"){
                        ChannelChatScreen(navController,viewmodel)
                    }
                    composable("videoCall"){
                        VideoCallScreen(viewmodel,"")
                    }
                }
            }
        }
    }
}

