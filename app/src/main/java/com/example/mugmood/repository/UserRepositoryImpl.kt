package com.example.mugmood.repository

import com.example.mugmood.model.UserModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.*

class UserRepositoryImplementation : UserRepository {
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
    private val ref: DatabaseReference = database.reference.child("users")

    override fun login(email: String, password: String, callback: (Boolean, String) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) callback(true, "Login Successfully")
                else callback(false, it.exception?.message ?: "Login failed")
            }
    }

    override fun register(email: String, password: String, callback: (Boolean, String, String) -> Unit) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) callback(true, "Register Successfully", auth.currentUser?.uid ?: "")
                else callback(false, it.exception?.message ?: "Registration failed", "")
            }
    }

    override fun addUserToDatabase(userId: String, model: UserModel, callback: (Boolean, String) -> Unit) {
        ref.child(userId).setValue(model).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "User added")
            else callback(false, it.exception?.message ?: "Failed to add user")
        }
    }

    override fun updateProfile(userId: String, data: MutableMap<String, Any?>, callback: (Boolean, String) -> Unit) {
        ref.child(userId).updateChildren(data).addOnCompleteListener {
            if (it.isSuccessful) callback(true, "Updated successfully")
            else callback(false, it.exception?.message ?: "Failed to update profile")
        }
    }

    override fun forgetPassword(email: String, callback: (Boolean, String) -> Unit) {
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener {
                if (it.isSuccessful) callback(true, "Email sent successfully to $email")
                else callback(false, it.exception?.message ?: "Failed to send reset email")
            }
    }

    override fun getCurrentUser(): FirebaseUser? = auth.currentUser

    override fun getUserById(userId: String, callback: (UserModel?, Boolean, String) -> Unit) {
        ref.child(userId).addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val user = snapshot.getValue(UserModel::class.java)
                if (user != null) callback(user, true, "Data fetched")
                else callback(null, false, "Not found")
            }

            override fun onCancelled(error: DatabaseError) {
                callback(null, false, error.message ?: "Error")
            }
        })
    }

    override fun logout(callback: (Boolean, String) -> Unit) {
        try {
            auth.signOut()
            callback(true, "Logout successfully")
        } catch (e: Exception) {
            callback(false, e.message ?: "Logout failed")
        }
    }
}
