package hu.bme.aut.android.handyneighbour.domain.usecases.company

import hu.bme.aut.android.handyneighbour.data.repository.company.ICompanyRepository
import hu.bme.aut.android.handyneighbour.domain.model.company.EmployeeDto

class AddEmployeeToCompanyUseCase(private val repository: ICompanyRepository) {
        suspend operator fun invoke(companyId: String, userId: String): Result<EmployeeDto> {
            return try {
                repository.addEmployeeToCompany(companyId, userId)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}