package hu.bme.aut.android.handyneighbour.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import hu.bme.aut.android.handyneighbour.data.auth.IAuthRepository
import hu.bme.aut.android.handyneighbour.data.auth.NetworkAuthRepository
import hu.bme.aut.android.handyneighbour.data.repository.chat.IChatRepository
import hu.bme.aut.android.handyneighbour.data.repository.chat.NetworkChatRepository
import hu.bme.aut.android.handyneighbour.data.repository.company.ICompanyRepository
import hu.bme.aut.android.handyneighbour.data.repository.company.NetworkCompanyRepository
import hu.bme.aut.android.handyneighbour.data.repository.servicepost.IPostRepository
import hu.bme.aut.android.handyneighbour.data.repository.servicepost.NetworkPostRepository
import hu.bme.aut.android.handyneighbour.data.repository.user.IUserRepository
import hu.bme.aut.android.handyneighbour.data.repository.user.NetworkUserRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        impl: NetworkUserRepository
    ): IUserRepository

    @Binds
    @Singleton
    abstract fun bindPostRepository(
        impl: NetworkPostRepository
    ): IPostRepository

    @Binds
    @Singleton
    abstract fun bindChatRepository(
        impl: NetworkChatRepository
    ): IChatRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        impl: NetworkAuthRepository
    ): IAuthRepository

    @Binds
    @Singleton
    abstract fun bindCompanyRepository(
        impl: NetworkCompanyRepository
    ): ICompanyRepository
}