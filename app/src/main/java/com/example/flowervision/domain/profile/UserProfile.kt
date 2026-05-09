package com.example.flowervision.domain.profile

import android.net.Uri

data class UserProfile(
    val userId: String? = null,
    val userPicture: Uri? = null,
    val userName: String? = null,
    val userEmail: String? = null,
    val isAnonymous: Boolean? = null
)