package hu.bme.aut.android.handyneighbour.data.network.apis

import hu.bme.aut.android.handyneighbour.domain.model.company.Company
import hu.bme.aut.android.handyneighbour.domain.model.company.EmployeeDto
import hu.bme.aut.android.handyneighbour.domain.model.company.OutgoingCompany
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Query

interface CompanyApi {

    @POST("/api/companies/create")
    suspend fun createCompany(@Body company: OutgoingCompany): Company

    @GET("/api/companies/my-company")
    suspend fun getMyCompany(): Response<Company>

    @POST("/api/companies/add-employee")
    suspend fun addEmployeeToCompany(
        @Query("employeeId") employeeId: String,
        @Query("companyId") companyId: String
    ): EmployeeDto

    @GET("/api/companies/get-employees")
    suspend fun getEmployeesForCompany(): List<EmployeeDto>

    @GET("/api/companies/potencial-employees")
    suspend fun getPotentialEmployees(): List<EmployeeDto>

    @Multipart
    @POST("/api/companies/avatar")
    suspend fun updateAvatar(
        @Part file: MultipartBody.Part,
        @Part("companyId") companyId: RequestBody
    ): Response<ResponseBody>
}