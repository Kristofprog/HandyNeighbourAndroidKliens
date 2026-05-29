package hu.bme.aut.android.handyneighbour.data.di

import android.content.Context
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import hu.bme.aut.android.handyneighbour.data.auth.AuthInterceptor
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.data.auth.TokenManager
import hu.bme.aut.android.handyneighbour.data.network.StompManager
import hu.bme.aut.android.handyneighbour.ui.util.LocalDateTimeAdapter
import java.time.LocalDateTime
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGson(): Gson = GsonBuilder()
        .registerTypeAdapter(LocalDateTime::class.java, LocalDateTimeAdapter())
        .create()

    @Provides
    @Singleton
    fun provideTokenManager(@ApplicationContext context: Context): TokenManager {
        return TokenManager(context)
    }

    @Provides
    @Singleton
    fun provideStompManager(tokenManager: TokenManager, gson: Gson): StompManager {
        return StompManager(tokenManager, gson)
    }

    @Provides
    @Singleton
    fun provideSessionManager(tokenManager: TokenManager, stompManager: StompManager): SessionManager {
        return SessionManager(tokenManager, stompManager)
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(
        tokenManager: TokenManager,
        sessionManager: SessionManager
    ): AuthInterceptor {
        return AuthInterceptor(tokenManager, sessionManager)
    }
}
