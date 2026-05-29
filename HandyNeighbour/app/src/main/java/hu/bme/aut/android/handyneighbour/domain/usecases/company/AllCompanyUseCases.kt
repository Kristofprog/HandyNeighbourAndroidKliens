package hu.bme.aut.android.handyneighbour.domain.usecases.company

import hu.bme.aut.android.handyneighbour.data.repository.company.ICompanyRepository

class AllCompanyUseCases (
    val repository: ICompanyRepository,
    val createCompany: CreateCompanyUseCase,
    val getMyCompany: GetMyCompanyUseCase,
    val addEmployeeToCompany: AddEmployeeToCompanyUseCase,
    val getEmployeesForCompany: GetEmployeesForCompanyUseCase,
    val searchUsers: SearchUsersUseCase,
    val updateAvatar: UpdateAvatarUseCase
)