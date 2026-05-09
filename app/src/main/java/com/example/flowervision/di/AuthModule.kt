package com.example.flowervision.di

import com.example.flowervision.data.service.authentication.FirebaseAuthenticationService
import com.example.flowervision.domain.interfaces.AuthService
import com.google.firebase.auth.FirebaseAuth
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Provides
    @Singleton
    fun provideAuthenticationService(auth: FirebaseAuth): AuthService {
        return FirebaseAuthenticationService(auth)
    }
}