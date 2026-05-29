package hu.bme.aut.android.handyneighbour.data.repository.company

import hu.bme.aut.android.handyneighbour.domain.model.company.Company
import hu.bme.aut.android.handyneighbour.domain.model.company.EmployeeDto
import hu.bme.aut.android.handyneighbour.domain.model.company.OutgoingCompany
import java.io.File

interface ICompanyRepository {
    suspend fun createCompany(company: OutgoingCompany): Result<Company>

    suspend fun getMyCompany(): Result<Company?>

    suspend fun addEmployeeToCompany(companyId: String, userId: String): Result<EmployeeDto>

    suspend fun getEmployeesForCompany(): Result<List<EmployeeDto>>

    suspend fun getPotentialEmployees(): Result<List<EmployeeDto>>

    suspend fun updateAvatar(companyId: String, file: File): Result<String>

}