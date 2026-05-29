package hu.bme.aut.android.handyneighbour.ui.screen.company

import android.net.Uri
import hu.bme.aut.android.handyneighbour.domain.model.company.Company
import hu.bme.aut.android.handyneighbour.domain.model.company.EmployeeDto
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost

data class CompanyState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val company: Company? = null,
    val employees: List<EmployeeDto> = emptyList(),
    val posts: List<ServicePost> = emptyList(),
    val isOwner: Boolean = false,

    // Modals visibility
    val isCreateModalOpen: Boolean = false,
    val isAddUserModalOpen: Boolean = false,

    // Form data for creation
    val createName: String = "",
    val createDescription: String = "",
    val pendingLogoUri: Uri? = null,

    // Employee Search
    val searchTerm: String = "",
    val potentialEmployees: List<EmployeeDto> = emptyList()
)