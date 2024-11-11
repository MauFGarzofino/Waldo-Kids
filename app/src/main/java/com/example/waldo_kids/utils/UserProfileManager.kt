package com.example.waldo_kids.utils

import android.widget.ImageView
import android.widget.TextView
import com.example.waldo_kids.R
import com.google.firebase.auth.FirebaseAuth
import com.squareup.picasso.Picasso

class UserProfileManager(
    private val userName: TextView,
    private val profileImage: ImageView,
    private val firebaseAuth: FirebaseAuth) {

    fun loadProfileImage() {
        userName.text = firebaseAuth.currentUser?.displayName.toString()
        Picasso.get()
            .load(firebaseAuth.currentUser?.photoUrl.toString())
            .placeholder(R.drawable.defaults)
            .error(R.drawable.error)
            .into(profileImage)
    }
}