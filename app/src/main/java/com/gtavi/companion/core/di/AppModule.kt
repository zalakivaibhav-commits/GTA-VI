package com.gtavi.companion.core.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.functions.FirebaseFunctions
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.gtavi.companion.BuildConfig
import com.gtavi.companion.core.auth.AuthHelper
import com.gtavi.companion.core.auth.FakeAuthHelper
import com.gtavi.companion.core.auth.RealAuthHelper
import com.gtavi.companion.core.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// ── Firebase SDK singletons ────────────────────────────────────────────────────
// These are always provided so the Firebase library doesn't crash on init.
// In fake-data mode they are created but never used for network calls.

@Module
@InstallIn(SingletonComponent::class)
object FirebaseModule {

    @Provides @Singleton
    fun provideFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    @Provides @Singleton
    fun provideFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides @Singleton
    fun provideFirebaseFunctions(): FirebaseFunctions =
        FirebaseFunctions.getInstance("us-central1")

    @Provides @Singleton
    fun provideFirebaseMessaging(): FirebaseMessaging = FirebaseMessaging.getInstance()

    @Provides @Singleton
    fun provideRemoteConfig(): FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
}

// ── Auth helper ────────────────────────────────────────────────────────────────

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {

    @Provides @Singleton
    fun provideAuthHelper(firebaseAuth: FirebaseAuth): AuthHelper =
        if (BuildConfig.USE_FAKE_DATA) FakeAuthHelper() else RealAuthHelper(firebaseAuth)
}

// ── Repository bindings (real vs fake) ────────────────────────────────────────
// Using @Provides (not @Binds) so we can branch on BuildConfig at graph construction.

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides @Singleton
    fun provideUserRepository(
        firestore: FirebaseFirestore, auth: FirebaseAuth
    ): UserRepository = if (BuildConfig.USE_FAKE_DATA) FakeUserRepository()
    else UserRepositoryImpl(firestore, auth)

    @Provides @Singleton
    fun provideNewsRepository(
        firestore: FirebaseFirestore
    ): NewsRepository = if (BuildConfig.USE_FAKE_DATA) FakeNewsRepository()
    else NewsRepositoryImpl(firestore)

    @Provides @Singleton
    fun provideQuizRepository(
        firestore: FirebaseFirestore
    ): QuizRepository = if (BuildConfig.USE_FAKE_DATA) FakeQuizRepository()
    else QuizRepositoryImpl(firestore)

    @Provides @Singleton
    fun provideLuckyDrawRepository(
        firestore: FirebaseFirestore
    ): LuckyDrawRepository = if (BuildConfig.USE_FAKE_DATA) FakeLuckyDrawRepository()
    else LuckyDrawRepositoryImpl(firestore)

    @Provides @Singleton
    fun provideCharacterRepository(
        firestore: FirebaseFirestore
    ): CharacterRepository = if (BuildConfig.USE_FAKE_DATA) FakeCharacterRepository()
    else CharacterRepositoryImpl(firestore)

    @Provides @Singleton
    fun provideMapRepository(
        firestore: FirebaseFirestore
    ): MapRepository = if (BuildConfig.USE_FAKE_DATA) FakeMapRepository()
    else MapRepositoryImpl(firestore)

    @Provides @Singleton
    fun provideTransactionRepository(
        firestore: FirebaseFirestore
    ): TransactionRepository = if (BuildConfig.USE_FAKE_DATA) FakeTransactionRepository()
    else TransactionRepositoryImpl(firestore)

    @Provides @Singleton
    fun provideNotificationRepository(
        firestore: FirebaseFirestore
    ): NotificationRepository = if (BuildConfig.USE_FAKE_DATA) FakeNotificationRepository()
    else NotificationRepositoryImpl(firestore)

    @Provides @Singleton
    fun provideRemoteConfigRepository(
        remoteConfig: FirebaseRemoteConfig
    ): RemoteConfigRepository = if (BuildConfig.USE_FAKE_DATA) FakeRemoteConfigRepository()
    else RemoteConfigRepositoryImpl(remoteConfig)
}
