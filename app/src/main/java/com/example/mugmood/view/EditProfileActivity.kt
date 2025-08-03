package com.example.mugmood.view

import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.os.Bundle
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase

class EditProfileActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            com.example.mugmood.ui.theme.MugMoodTheme {
                EditProfileScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen() {
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val currentUser = FirebaseAuth.getInstance().currentUser

    var name by remember { mutableStateOf(currentUser?.displayName ?: "") }
    var email by remember { mutableStateOf(currentUser?.email ?: "") }
    var showPasswordDialog by remember { mutableStateOf(false) }

    var isUpdating by remember { mutableStateOf(false) }

    val mutedBrown = Color(0xFF6F4E37)
    val lightBg = Color(0xFFFFF8F0)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(lightBg)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
            if (currentUser?.photoUrl != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(currentUser.photoUrl)
                        .diskCachePolicy(CachePolicy.DISABLED)
                        .memoryCachePolicy(CachePolicy.DISABLED)
                        .build(),
                    contentDescription = "Profile Image",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.profilepicplaceholder),
                    contentDescription = "Placeholder",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        Spacer(Modifier.height(16.dp))

        Button(
            enabled = !isUpdating,
            onClick = {
                focusManager.clearFocus()
                if (currentUser != null) {
                    isUpdating = true
                    val profileUpdates = userProfileChangeRequest {
                        displayName = name
                    }
                    currentUser.updateProfile(profileUpdates).addOnCompleteListener { profileTask ->
                        if (profileTask.isSuccessful) {
                            updateEmailWithReauth(currentUser, email, context) { success ->
                                if (success) {
                                    val userId = currentUser.uid
                                    val userMap = mapOf(
                                        "firstName" to name,
                                        "email" to email,
                                        "image" to (currentUser.photoUrl?.toString() ?: "")
                                    )
                                    FirebaseDatabase.getInstance().getReference("users").child(userId)
                                        .updateChildren(userMap)
                                        .addOnSuccessListener {
                                            Toast.makeText(context, "Profile updated", Toast.LENGTH_SHORT).show()
                                            isUpdating = false
                                        }.addOnFailureListener {
                                            Toast.makeText(context, "Failed to update user data", Toast.LENGTH_SHORT).show()
                                            isUpdating = false
                                        }
                                } else {
                                    isUpdating = false
                                }
                            }
                        } else {
                            Toast.makeText(context, "Profile update failed", Toast.LENGTH_SHORT).show()
                            isUpdating = false
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = mutedBrown)
        ) {
            if (isUpdating) {
                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
            } else {
                Text("Save Changes", color = Color.White)
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(onClick = { showPasswordDialog = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color.Red), shape = RoundedCornerShape(8.dp)) {
            Text("Change Password", color = Color.White)
        }
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(onDismiss = { showPasswordDialog = false }, onChange = { current, new ->
            val user = FirebaseAuth.getInstance().currentUser
            if (user != null && user.email != null) {
                val credential = EmailAuthProvider.getCredential(user.email!!, current)
                user.reauthenticate(credential).addOnSuccessListener {
                    user.updatePassword(new).addOnSuccessListener {
                        Toast.makeText(context, "Password updated", Toast.LENGTH_SHORT).show()
                    }.addOnFailureListener {
                        Toast.makeText(context, "Failed to update password", Toast.LENGTH_SHORT).show()
                    }
                }.addOnFailureListener {
                    Toast.makeText(context, "Authentication failed", Toast.LENGTH_SHORT).show()
                }
            }
            showPasswordDialog = false
        })
    }
}

private fun updateEmailWithReauth(user: com.google.firebase.auth.FirebaseUser, newEmail: String, context: android.content.Context, callback: (Boolean) -> Unit) {
    if (user.email == newEmail) {
        callback(true)
        return
    }
    Toast.makeText(context, "Email update requires re-authentication", Toast.LENGTH_LONG).show()
    callback(false)
}

@Composable
fun ChangePasswordDialog(onDismiss: () -> Unit, onChange: (String, String) -> Unit) {
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var visibilityCurrent by remember { mutableStateOf(false) }
    var visibilityNew by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Password", color = Color(0xFF6F4E37)) },
        text = {
            Column {
                OutlinedTextField(
                    value = currentPassword,
                    onValueChange = { currentPassword = it },
                    label = { Text("Current Password") },
                    visualTransformation = if (visibilityCurrent) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { visibilityCurrent = !visibilityCurrent }) {
                            Icon(if (visibilityCurrent) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null)
                        }
                    }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = newPassword,
                    onValueChange = { newPassword = it },
                    label = { Text("New Password") },
                    visualTransformation = if (visibilityNew) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { visibilityNew = !visibilityNew }) {
                            Icon(if (visibilityNew) Icons.Default.Visibility else Icons.Default.VisibilityOff, contentDescription = null)
                        }
                    }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (currentPassword.isNotBlank() && newPassword.isNotBlank()) {
                    onChange(currentPassword, newPassword)
                }
            }) {
                Text("Change", color = Color(0xFF6F4E37))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(0xFF6F4E37))
            }
        }
    )
}
