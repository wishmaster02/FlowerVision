package com.example.flowervision.data.service.authentication

import com.example.flowervision.domain.profile.UserProfile
import com.example.flowervision.domain.interfaces.AuthService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseAuthenticationService @Inject constructor (
    private val auth: FirebaseAuth
) : AuthService {

    override val userId: String get() = auth.currentUser?.uid.orEmpty()

    override suspend fun hasUserSignedIn(): Boolean {
        return auth.currentUser != null
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    override suspend fun signIn(email: String, password: String) {
        auth.signInWithEmailAndPassword(email, password).await()
    }

    override suspend fun signInWithGoogle(token: String) {
        val firebaseCredential = GoogleAuthProvider.getCredential(token, null)
        auth.signInWithCredential(firebaseCredential).await()
    }

    override suspend fun signUp(userName: String, email: String, password: String) {
        auth.createUserWithEmailAndPassword(email, password).await()
    }

    override suspend fun getUserProfileData(): UserProfile? {
        return auth.currentUser.toUserProfileData()
    }

    override suspend fun createAnonymousAccount() {
        auth.signInAnonymously().await()
    }

    override suspend fun userIsAnonymous() : Boolean {
        return auth.currentUser?.isAnonymous == true
    }

    override suspend fun deleteAccount() {
        auth.currentUser!!.delete().await()
    }

    private fun FirebaseUser?.toUserProfileData(): UserProfile {
        return if(this == null) {
            throw IllegalStateException("Unauthenticated user.")
        } else {
            UserProfile(
                userId = uid,
                userPicture = photoUrl,
                userName = displayName,
                userEmail = email,
                isAnonymous = isAnonymous
            )
        }
    }
}