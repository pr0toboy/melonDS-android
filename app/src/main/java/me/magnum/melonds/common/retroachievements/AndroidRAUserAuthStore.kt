package me.magnum.melonds.common.retroachievements

import android.content.SharedPreferences
import androidx.core.content.edit
import me.magnum.rcheevosapi.RAUserAuthStore
import me.magnum.rcheevosapi.model.RAUserAuth

class AndroidRAUserAuthStore(
    private val sharedPreferences: SharedPreferences,
    legacyPreferences: SharedPreferences,
) : RAUserAuthStore {

    private companion object {
        const val USERNAME_KEY = "ra_username"
        const val TOKEN_KEY = "ra_token"
    }

    init {
        // One-time migration: previously the RA credentials lived in the default
        // SharedPreferences, which is included in Android Auto Backup / device
        // transfer. They now live in their own file that's excluded from backup.
        val legacyUsername = legacyPreferences.getString(USERNAME_KEY, null)
        val legacyToken = legacyPreferences.getString(TOKEN_KEY, null)
        if (legacyUsername != null || legacyToken != null) {
            sharedPreferences.edit {
                if (legacyUsername != null) putString(USERNAME_KEY, legacyUsername)
                if (legacyToken != null) putString(TOKEN_KEY, legacyToken)
            }
            legacyPreferences.edit {
                remove(USERNAME_KEY)
                remove(TOKEN_KEY)
            }
        }
    }

    override suspend fun storeUserAuth(userAuth: RAUserAuth.Authenticated) {
        sharedPreferences.edit {
            putString(USERNAME_KEY, userAuth.username)
            putString(TOKEN_KEY, userAuth.token)
        }
    }

    override suspend fun getUserAuth(): RAUserAuth? {
        val username = sharedPreferences.getString(USERNAME_KEY, null) ?: return null
        val token = sharedPreferences.getString(TOKEN_KEY, null) ?: return RAUserAuth.AuthenticationExpired(username)

        return RAUserAuth.Authenticated(username, token)
    }

    override suspend fun clearUserAuth() {
        sharedPreferences.edit {
            remove(USERNAME_KEY)
            remove(TOKEN_KEY)
        }
    }

    override suspend fun clearUserToken() {
        sharedPreferences.edit {
            remove(TOKEN_KEY)
        }
    }
}