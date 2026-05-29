package hu.bme.aut.android.handyneighbour.ui.screen.profile

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.domain.model.user.OutgoingUserDetail
import hu.bme.aut.android.handyneighbour.domain.usecases.servicepost.AllServicePostUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.user.AllUserUseCases
import hu.bme.aut.android.handyneighbour.ui.model.UiText
import hu.bme.aut.android.handyneighbour.ui.util.UriToFileHelper
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sessionManager: SessionManager,
    private val userUseCases: AllUserUseCases,
    private val servicePostUseCases: AllServicePostUseCases,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState(userId = sessionManager.user.value?.id ?: ""))
    val state = _state.asStateFlow()

    private val _uiEvent = Channel<ProfileViewEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        loadInitialData()
    }

    fun onEvent(event: ProfileEvent) {
        when (event) {
            is ProfileEvent.ToggleEdit -> {
                val s = _state.value
                if (!s.isEditing) {
                    _state.update { it.copy(
                        isEditing = true,
                        editFullName = s.user?.fullName ?: "",
                        editPhoneNumber = s.user?.phoneNumber ?: "",
                        editNotifyOnMatch = s.user?.notifyOnMatch ?: true,
                        editMaxMatchDistance = s.user?.maxMatchDistanceKm?.toFloat() ?: 5f,
                        editInterestedCategories = s.user?.interestedCategories ?: emptyList()
                    ) }
                } else {
                    _state.update { it.copy(isEditing = false) }
                }
            }
            is ProfileEvent.NameChanged -> _state.update { it.copy(editFullName = event.value) }
            is ProfileEvent.PhoneChanged -> _state.update { it.copy(editPhoneNumber = event.value) }
            is ProfileEvent.NotifyToggle -> _state.update { it.copy(editNotifyOnMatch = event.value) }
            is ProfileEvent.RadiusChanged -> _state.update { it.copy(editMaxMatchDistance = event.value) }
            is ProfileEvent.CategoriesChanged -> _state.update { it.copy(editInterestedCategories = event.value) }

            is ProfileEvent.Save -> saveChanges()
            is ProfileEvent.UploadAvatar -> uploadAvatar(event.uri)
            is ProfileEvent.SignOut -> signOut()
        }
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val user = userUseCases.getUserDetail().getOrThrow()
                val posts = servicePostUseCases.getMyServicePosts().getOrThrow()
                val options = userUseCases.getPreferenceOptions().getOrThrow()

                _state.update { it.copy(
                    user = user,
                    myPosts = posts,
                    preferenceOptions = options,
                    isLoading = false
                ) }
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false) }
                _uiEvent.send(ProfileViewEvent.Error(UiText.DynamicString(e.message ?: "Load failed")))
            }
        }
    }

    private fun saveChanges() {
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            val s = _state.value
            val updateDto = OutgoingUserDetail(
                fullName = s.editFullName,
                phoneNumber = s.editPhoneNumber,
                notifyOnMatch = s.editNotifyOnMatch,
                maxMatchDistanceKm = s.editMaxMatchDistance.toDouble(),
                interestedCategories = s.editInterestedCategories
            )

            userUseCases.updateUserProfile(updateDto).onSuccess { updatedUser ->
                _state.update { it.copy(user = updatedUser, isEditing = false, isSaving = false) }
            }.onFailure { e ->
                _state.update { it.copy(isSaving = false) }
                _uiEvent.send(ProfileViewEvent.Error(UiText.DynamicString("Save failed")))
            }
        }
    }

    private fun uploadAvatar(uri: Uri) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            try {
                val file = UriToFileHelper.getFile(context, uri)
                userUseCases.uploadAvatar(file).getOrThrow()
                loadInitialData()
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false) }
                _uiEvent.send(ProfileViewEvent.Error(UiText.DynamicString("Avatar upload failed")))
            }
        }
    }

    private fun signOut() {
        viewModelScope.launch {
            sessionManager.logout()
            _uiEvent.send(ProfileViewEvent.SignedOut)
        }
    }
}
