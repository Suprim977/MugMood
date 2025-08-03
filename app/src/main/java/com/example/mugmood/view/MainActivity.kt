package com.example.mugmood.view

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.mugmood.LoginActivity
import com.example.mugmood.repository.UserRepositoryImplementation
import com.example.mugmood.ui.theme.MugMoodTheme
import com.example.mugmood.viewmodel.UserViewModel
import com.google.firebase.auth.FirebaseAuth
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

class MainActivity : ComponentActivity() {

    private lateinit var userViewModel: UserViewModel

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
            return
        }

        // Create ViewModel with its repository dependency
        val factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(UserViewModel::class.java)) {
                    @Suppress("UNCHECKED_CAST")
                    return UserViewModel(UserRepositoryImplementation()) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
        userViewModel = ViewModelProvider(this, factory)[UserViewModel::class.java]

        setContent {
            MugMoodTheme {
                val userEmail by userViewModel.userEmail.observeAsState(currentUser.email ?: "Guest")

                Scaffold(
                    topBar = {
                        TopAppBar(title = { Text("Welcome") })
                    }
                ) { innerPadding ->
                    Greeting(
                        name = userEmail,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MugMoodTheme {
        Greeting("Guest")
    }
}
