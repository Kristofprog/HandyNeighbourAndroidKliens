package hu.bme.aut.android.handyneighbour.data.repository.company

import hu.bme.aut.android.handyneighbour.data.network.apis.CompanyApi
import hu.bme.aut.android.handyneighbour.domain.model.company.Company
import hu.bme.aut.android.handyneighbour.domain.model.company.EmployeeDto
import hu.bme.aut.android.handyneighbour.domain.model.company.OutgoingCompany
import jakarta.inject.Inject
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class NetworkCompanyRepository @Inject constructor(
    private val companyApi: CompanyApi
) : ICompanyRepository {
    override suspend fun createCompany(company: OutgoingCompany): Result<Company> {
        return try {
            val response = companyApi.createCompany(company)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }

    }

    override suspend fun getMyCompany(): Result<Company?> {
        return try {
            val response = companyApi.getMyCompany()

            // User doesn't have a company
            if (response.code() == 204) {
                return Result.success(null)
            }

            // User has a company
            if (response.isSuccessful) {
                val body = response.body()
                Result.success(body)
            } else {
                Result.failure(Exception("API Error: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun addEmployeeToCompany(
        companyId: String,
        userId: String
    ): Result<EmployeeDto> {
        return try {
            val response = companyApi.addEmployeeToCompany(companyId, userId)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getEmployeesForCompany(): Result<List<EmployeeDto>> {
        return try {
            val response = companyApi.getEmployeesForCompany()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getPotentialEmployees(): Result<List<EmployeeDto>> {
        return try {
            val response = companyApi.getPotentialEmployees()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateAvatar(
        companyId: String,
        file: File
    ): Result<String> {
        return try {
            val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())
            val filePart = MultipartBody.Part.createFormData("file", file.name, requestFile)

            val idPart = companyId.toRequestBody("text/plain".toMediaTypeOrNull())

            val response = companyApi.updateAvatar(filePart, idPart)

            if (response.isSuccessful) {
                val fileName = response.body()?.string() ?: ""
                Result.success(fileName)
            } else {
                Result.failure(Exception("Upload failed: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}