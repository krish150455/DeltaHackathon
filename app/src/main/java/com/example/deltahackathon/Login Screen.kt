package com.example.deltahackathon

import android.annotation.SuppressLint
import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun LoginScreen(navController: NavController,viewmodel: DTeamsViewmodel){

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val token by viewmodel.token.collectAsState()


    LaunchedEffect(viewmodel.authError) {
        if (viewmodel.authError.isNotBlank()){
            delay(5000)
            viewmodel.authError=""
        }
    }

    LaunchedEffect(token) {
        if (token.isNotBlank()) {
            navController.navigate("home"){
                popUpTo("login") {
                    inclusive = true
                }
            }
        }
    }

    //Google Sign-in Stuffs
    val credentialManager = CredentialManager.create(context)
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(false)
        .setServerClientId("393202044303-104q3fid0q4n2nnm3mjoonot14qiukcq.apps.googleusercontent.com")
        .setAutoSelectEnabled(true)
        .build()
    val credentialRequest = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    BoxWithConstraints(modifier=Modifier.fillMaxSize().background(Color.White).padding(vertical=40.dp, horizontal = 20.dp)){
        val width = maxWidth
        val height = maxHeight
        Column(modifier= Modifier.align(Alignment.TopCenter)) {
            Spacer(modifier=Modifier.height(0.25f*height))
            Text(
                text = "LOGIN",
                fontSize = 40.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = Color(0xFF018786)
            )
            Spacer(modifier=Modifier.height(6.dp))
        }

        Column(modifier=Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally){
            Spacer(modifier=Modifier.height(10.dp))

            OutlinedButton(
                onClick = { scope.launch{
                    try {
                        val result = credentialManager.getCredential(context, credentialRequest)
                        val credential = result.credential

                        if (credential is CustomCredential &&
                            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                            val idToken = googleIdTokenCredential.idToken
                            Log.d("LOGIN", "Token = $idToken")
                            viewmodel.googleLogin(idToken)

                        } else {
                            println("error")
                        }
                    } catch (e: Exception) {
                        println("Sign-in failed: ${e.localizedMessage}")
                    }
                } },
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(width = 1.dp, color = Color(0xFF018786)),
                modifier = Modifier.height(40.dp).fillMaxWidth(0.8f)
            ) {
                Icon(
                    painter = painterResource(id = android.R.drawable.ic_menu_compass),
                    contentDescription = "Google Logo",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = "Sign in with Google",
                    color = Color(0xFF1F1F1F),
                    fontSize = 14.sp
                )
            }

            Spacer(modifier=Modifier.height(5.dp))

        }
    }
}

@Preview(showBackground = true)
@Composable
fun SomeRandPreview() {

}

