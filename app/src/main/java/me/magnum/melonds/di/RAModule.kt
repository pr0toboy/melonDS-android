package me.magnum.melonds.di

import android.content.Context
import android.content.SharedPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import me.magnum.melonds.common.network.MelonOkHttpInterceptor
import me.magnum.melonds.common.retroachievements.AndroidRASignatureProvider
import me.magnum.melonds.common.retroachievements.AndroidRAUserAuthStore
import me.magnum.rcheevosapi.RASignatureProvider
import me.magnum.rcheevosapi.RAApi
import me.magnum.rcheevosapi.RAUserAuthStore
import okhttp3.OkHttpClient
import javax.inject.Named
import javax.inject.Singleton

private const val RA_AUTH_PREFS_FILE = "ra_auth"

@Module
@InstallIn(SingletonComponent::class)
object RAModule {

    @Provides
    fun provideMelonOkHttpInterceptor(@ApplicationContext context: Context): MelonOkHttpInterceptor {
        return MelonOkHttpInterceptor(context)
    }

    @Provides
    @Named("ra-api-client")
    fun provideRAApiOkHttpClient(melonOkHttpInterceptor: MelonOkHttpInterceptor): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(melonOkHttpInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRAUserAuthStore(
        @ApplicationContext context: Context,
        defaultSharedPreferences: SharedPreferences,
    ): RAUserAuthStore {
        // Stored in a dedicated file so backup/device-transfer rules can exclude
        // it without affecting the user's regular settings.
        val authPrefs = context.getSharedPreferences(RA_AUTH_PREFS_FILE, Context.MODE_PRIVATE)
        return AndroidRAUserAuthStore(authPrefs, defaultSharedPreferences)
    }

    @Provides
    @Singleton
    fun provideRAAchievementSignatureProvider(): RASignatureProvider {
        return AndroidRASignatureProvider()
    }

    @Provides
    @Singleton
    fun provideRAApi(@Named("ra-api-client") client: OkHttpClient, json: Json, userAuthStore: RAUserAuthStore, achievementSignatureProvider: RASignatureProvider): RAApi {
        return RAApi(
            okHttpClient = client,
            json = json,
            userAuthStore = userAuthStore,
            signatureProvider = achievementSignatureProvider,
        )
    }
}