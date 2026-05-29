package hu.bme.aut.android.handyneighbour.domain.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import hu.bme.aut.android.handyneighbour.data.auth.IAuthRepository
import hu.bme.aut.android.handyneighbour.domain.usecases.auth.AllAuthenticationUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.auth.AuthenticateUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.auth.SignOutUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.auth.SignUpUseCase
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthUseCaseModule {

    @Provides
    @Singleton
    fun provideAuthenticateUseCase(
        repository: IAuthRepository
    ): AuthenticateUseCase = AuthenticateUseCase(repository)

    @Provides
    @Singleton
    fun provideSignUpUseCase(
        repository: IAuthRepository
    ): SignUpUseCase = SignUpUseCase(repository)

    @Provides
    @Singleton
    fun provideSignOutUseCase(
        repository: IAuthRepository
    ): SignOutUseCase = SignOutUseCase(repository)

    @Provides
    @Singleton
    fun provideAllAuthenticationUseCases(
        authenticate: AuthenticateUseCase,
        signUp: SignUpUseCase,
        signOut: SignOutUseCase
    ): AllAuthenticationUseCases = AllAuthenticationUseCases( authenticate, signUp, signOut )

}