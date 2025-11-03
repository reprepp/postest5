package com.example.postest5150.model

import android.net.Uri

data class Post(
    var username: String,
    var caption: String,
    var imageUri: Uri
)
