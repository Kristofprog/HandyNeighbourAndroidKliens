package hu.bme.aut.android.handyneighbour.domain.usecases.company

import hu.bme.aut.android.handyneighbour.data.repository.company.ICompanyRepository
import hu.bme.aut.android.handyneighbour.domain.model.company.Company
import hu.bme.aut.android.handyneighbour.domain.model.company.OutgoingCompany

class CreateCompanyUseCase(private val repository: ICompanyRepository) {
    suspend operator fun invoke(company: OutgoingCompany): Result<Company> {
        return try {
            repository.createCompany(company)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}