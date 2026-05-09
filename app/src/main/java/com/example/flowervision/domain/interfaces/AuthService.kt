package com.example.flowervision.domain.interfaces

import com.example.flowervision.domain.profile.UserProfile

interface AuthService {
    val userId: String
    suspend fun hasUserSignedIn(): Boolean
    suspend fun signOut()
    suspend fun signIn(email: String, password: String)
    suspend fun signInWithGoogle(token: String)
    suspend fun signUp(userName: String, email: String, password: String)
    suspend fun getUserProfileData(): UserProfile?
    suspend fun createAnonymousAccount()
    suspend fun userIsAnonymous(): Boolean
    suspend fun deleteAccount()
}