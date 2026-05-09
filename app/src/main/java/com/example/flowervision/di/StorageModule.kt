package com.example.flowervision.di

import com.example.flowervision.data.service.storage.FirebaseStorageService
import com.example.flowervision.domain.interfaces.AuthService
import com.example.flowervision.domain.interfaces.StorageService
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {

    @Provides
    @Singleton
    fun provideFirebaseFirestore(): FirebaseFirestore {
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseStorage(): FirebaseStorage {
        return FirebaseStorage.getInstance()
    }

    @Provides
    @Singleton
    fun provideStorageService(storage: FirebaseStorage, auth: AuthService): StorageService {
        return FirebaseStorageService(storage, auth)
    }
}