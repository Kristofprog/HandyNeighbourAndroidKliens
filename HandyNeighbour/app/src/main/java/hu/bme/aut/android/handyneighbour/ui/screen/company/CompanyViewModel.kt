package hu.bme.aut.android.handyneighbour.ui.screen.company

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.domain.model.company.OutgoingCompany
import hu.bme.aut.android.handyneighbour.domain.usecases.company.AllCompanyUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.servicepost.AllServicePostUseCases
import hu.bme.aut.android.handyneighbour.ui.util.UriToFileHelper
import jakarta.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CompanyViewModel @Inject constructor(
    private val companyUseCases: AllCompanyUseCases,
    private val postUseCases: AllServicePostUseCases,
    private val sessionManager: SessionManager,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _state = MutableStateFlow(CompanyState())
    val state = _state.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            companyUseCases.getMyCompany().onSuccess { company ->
                if (company == null) {
                    _state.update { it.copy(company = null, isLoading = false) }
                    return@onSuccess
                }

                val employees = async { companyUseCases.getEmployeesForCompany().getOrDefault(emptyList()) }
                val posts = async { postUseCases.getCompanyPosts(company.id).getOrDefault(emptyList()) }

                _state.update { it.copy(
                    company = company,
                    employees = employees.await(),
                    posts = posts.await(),
                    isOwner = company.ownerId == sessionManager.user.value?.id,
                    isLoading = false
                ) }
            }
        }
    }

    fun onEvent(event: CompanyEvent) {
        when (event) {
            is CompanyEvent.NameChanged -> _state.update { it.copy(createName = event.name) }
            is CompanyEvent.DescriptionChanged -> _state.update { it.copy(createDescription = event.desc) }
            is CompanyEvent.LogoSelected -> _state.update { it.copy(pendingLogoUri = event.uri) }
            is CompanyEvent.ToggleCreateModal -> _state.update { it.copy(isCreateModalOpen = !it.isCreateModalOpen) }
            is CompanyEvent.ToggleAddUserModal -> {
                _state.update { it.copy(isAddUserModalOpen = !it.isAddUserModalOpen) }
                if (_state.value.isAddUserModalOpen) loadPotentialEmployees()
            }
            is CompanyEvent.SearchTermChanged -> _state.update { it.copy(searchTerm = event.term) }
            is CompanyEvent.CreateCompany -> handleCreateCompany()
            is CompanyEvent.AddEmployee -> handleAddEmployee(event.userId)
            is CompanyEvent.UpdateLogo -> handleUpdateLogo(event.uri)
            CompanyEvent.Refresh -> loadData()
        }
    }

    private fun handleCreateCompany() {
        viewModelScope.launch {
            val s = _state.value
            _state.update { it.copy(isSaving = true) }
            try {
                val company = companyUseCases.createCompany(
                    OutgoingCompany(s.createName, s.createDescription)
                ).getOrThrow()

                s.pendingLogoUri?.let { uri ->
                    val file = UriToFileHelper.getFile(context, uri)
                    companyUseCases.updateAvatar(company.id, file).getOrThrow()
                }

                _state.update { it.copy(isCreateModalOpen = false, isSaving = false) }
                loadData()
            } catch (e: Exception) {
                _state.update { it.copy(isSaving = false) }
            }
        }
    }

    private fun handleAddEmployee(userId: String) {
        viewModelScope.launch {
            val companyId = _state.value.company?.id ?: return@launch
            companyUseCases.addEmployeeToCompany(userId, companyId).onSuccess {
                loadData()
            }
        }
    }

    private fun loadPotentialEmployees() {
        viewModelScope.launch {
            companyUseCases.searchUsers().onSuccess { list ->
                _state.update { it.copy(potentialEmployees = list) }
            }
        }
    }

    private fun handleUpdateLogo(uri: android.net.Uri) {
        viewModelScope.launch {
            val companyId = _state.value.company?.id ?: return@launch
            _state.update { it.copy(isSaving = true) }
            try {
                val file = UriToFileHelper.getFile(context, uri)
                companyUseCases.updateAvatar(companyId, file).getOrThrow()
                loadData()
            } finally {
                _state.update { it.copy(isSaving = false) }
            }
        }
    }
}