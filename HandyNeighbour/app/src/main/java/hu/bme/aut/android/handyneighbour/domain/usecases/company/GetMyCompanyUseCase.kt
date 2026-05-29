package hu.bme.aut.android.handyneighbour.domain.usecases.company

import hu.bme.aut.android.handyneighbour.data.repository.company.ICompanyRepository
import hu.bme.aut.android.handyneighbour.domain.model.company.Company

class GetMyCompanyUseCase(private val repository: ICompanyRepository) {
    suspend operator fun invoke(): Result<Company?> {
        return try {
            repository.getMyCompany()
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}