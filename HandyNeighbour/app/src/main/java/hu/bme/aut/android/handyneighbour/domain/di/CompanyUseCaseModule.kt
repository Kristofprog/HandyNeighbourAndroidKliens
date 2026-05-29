package hu.bme.aut.android.handyneighbour.domain.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import hu.bme.aut.android.handyneighbour.data.repository.company.ICompanyRepository
import hu.bme.aut.android.handyneighbour.domain.usecases.company.AddEmployeeToCompanyUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.company.AllCompanyUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.company.CreateCompanyUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.company.GetEmployeesForCompanyUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.company.GetMyCompanyUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.company.SearchUsersUseCase
import hu.bme.aut.android.handyneighbour.domain.usecases.company.UpdateAvatarUseCase
import jakarta.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CompanyUseCaseModule {

    @Provides
    @Singleton
    fun provideCreateCompanyUseCase(
        repository: ICompanyRepository
    ): CreateCompanyUseCase = CreateCompanyUseCase(repository)

    @Provides
    @Singleton
    fun provideGetMyCompanyUseCase(
        repository: ICompanyRepository
    ): GetMyCompanyUseCase = GetMyCompanyUseCase(repository)

    @Provides
    @Singleton
    fun provideAddEmployeeToCompanyUseCase(
        repository: ICompanyRepository
    ): AddEmployeeToCompanyUseCase = AddEmployeeToCompanyUseCase(repository)

    @Provides
    @Singleton
    fun provideGetEmployeesForCompanyUseCase(
        repository: ICompanyRepository
    ): GetEmployeesForCompanyUseCase = GetEmployeesForCompanyUseCase(repository)

    @Provides
    @Singleton
    fun provideSearchUsersUseCase(
        repository: ICompanyRepository
    ): SearchUsersUseCase = SearchUsersUseCase(repository)

    @Provides
    @Singleton
    fun provideUpdateAvatarUseCase(
        repository: ICompanyRepository
    ): UpdateAvatarUseCase = UpdateAvatarUseCase(repository)

    @Provides
    @Singleton
    fun provideAllCompanyUseCases(
        repository: ICompanyRepository,
        createCompany: CreateCompanyUseCase,
        getMyCompany: GetMyCompanyUseCase,
        addEmployeeToCompany: AddEmployeeToCompanyUseCase,
        getEmployeesForCompany: GetEmployeesForCompanyUseCase,
        searchUsers: SearchUsersUseCase,
        updateAvatar: UpdateAvatarUseCase
    ): AllCompanyUseCases = AllCompanyUseCases(
        repository,
        createCompany,
        getMyCompany,
        addEmployeeToCompany,
        getEmployeesForCompany,
        searchUsers,
        updateAvatar
    )
}