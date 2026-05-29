package hu.bme.aut.android.handyneighbour.domain.usecases.company

import hu.bme.aut.android.handyneighbour.data.repository.company.ICompanyRepository
import hu.bme.aut.android.handyneighbour.domain.model.company.EmployeeDto

class GetEmployeesForCompanyUseCase(private val repository: ICompanyRepository) {
    suspend operator fun invoke(): Result<List<EmployeeDto>> {
        return try {
            repository.getEmployeesForCompany()
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}