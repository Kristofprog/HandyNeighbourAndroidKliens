package hu.bme.aut.android.handyneighbour.domain.usecases.company

import hu.bme.aut.android.handyneighbour.data.repository.company.ICompanyRepository
import java.io.File

class UpdateAvatarUseCase(private val repository: ICompanyRepository) {
    suspend operator fun invoke(companyId: String, file: File): Result<String> {
        return try {
            repository.updateAvatar(companyId, file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}