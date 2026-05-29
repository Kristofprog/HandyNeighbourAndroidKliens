package hu.bme.aut.android.handyneighbour.ui.screen.company

import android.net.Uri

sealed class CompanyEvent {
    // Modal Toggles
    object ToggleCreateModal : CompanyEvent()
    object ToggleAddUserModal : CompanyEvent()

    // Company Creation
    data class NameChanged(val name: String) : CompanyEvent()
    data class DescriptionChanged(val desc: String) : CompanyEvent()
    data class LogoSelected(val uri: Uri?) : CompanyEvent()
    object CreateCompany : CompanyEvent()

    // Employee Management
    data class SearchTermChanged(val term: String) : CompanyEvent()
    data class AddEmployee(val userId: String) : CompanyEvent()

    data class UpdateLogo(val uri: Uri) : CompanyEvent()
    object Refresh : CompanyEvent()
}