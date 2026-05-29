package hu.bme.aut.android.handyneighbour.ui.screen.servicepost_create

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.play.integrity.internal.s
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import hu.bme.aut.android.handyneighbour.data.auth.IAuthRepository
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.data.repository.company.ICompanyRepository
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.OutgoingServicePost
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.PostType
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost
import hu.bme.aut.android.handyneighbour.domain.usecases.servicepost.AllServicePostUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.user.AllUserUseCases
import hu.bme.aut.android.handyneighbour.ui.model.UiText
import hu.bme.aut.android.handyneighbour.ui.util.UiEvent
import hu.bme.aut.android.handyneighbour.ui.util.UriToFileHelper
import jakarta.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class CreatePostViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val servicePostUseCases: AllServicePostUseCases,
    private val companyRepository: ICompanyRepository,
    private val sessionManager: SessionManager,
) : ViewModel() {

    private val _state = MutableStateFlow(CreatePostState())
    val state = _state.asStateFlow()

    private val _uiEvent = Channel<UiEvent>()
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        checkUserCompany()
    }

    private fun checkUserCompany() {
        viewModelScope.launch {
            companyRepository.getMyCompany().onSuccess { company ->
                if (company != null) {
                    _state.update { it.copy(
                        hasCompany = true,
                        companyId = company.id
                    ) }
                }
            }
        }
    }

    fun onEvent(event: CreatePostEvent) {
        when (event) {
            is CreatePostEvent.TitleChanged -> {
                _state.update { it.copy(title = event.text) }
            }
            is CreatePostEvent.CategoryChanged -> {
                _state.update { it.copy(category = event.text) }
            }
            is CreatePostEvent.DescriptionChanged -> {
                _state.update { it.copy(description = event.text) }
            }
            is CreatePostEvent.PriceChanged -> {
                if (event.text.all { it.isDigit() || it == '.' }) {
                    _state.update { it.copy(price = event.text) }
                }
            }
            is CreatePostEvent.IsProviderChanged -> {
                _state.update { it.copy(isProvider = event.isProvider) }
            }
            is CreatePostEvent.LocationSelected -> {
                _state.update {
                    it.copy(
                        selectedLatitude = event.lat,
                        selectedLongitude = event.lng,
                        isLocationPickerOpen = false
                    )
                }
            }
            is CreatePostEvent.ToggleLocationPicker -> {
                _state.update { it.copy(isLocationPickerOpen = !it.isLocationPickerOpen) }
            }
            is CreatePostEvent.ImagesSelected -> {
                _state.update { it.copy(images = it.images + event.uris) }
            }
            is CreatePostEvent.ImageRemoved -> {
                _state.update {
                    val newList = it.images.toMutableList()
                    newList.removeAt(event.index)
                    val newMainIndex = if (it.mainImageIndex >= newList.size) 0 else it.mainImageIndex
                    it.copy(images = newList, mainImageIndex = newMainIndex)
                }
            }
            is CreatePostEvent.PostAsCompanyChanged -> {
                _state.update { it.copy(postAsCompany = event.postAsCompany) }
            }
            is CreatePostEvent.SetMainImage -> {
                _state.update { it.copy(mainImageIndex = event.index) }
            }
            is CreatePostEvent.Submit -> {
                onSubmit()
            }
        }
    }

    private fun onSubmit() {
        val currentState = state.value
        val userId = sessionManager.user.value?.id

        if (userId == null) {
            viewModelScope.launch {
                _uiEvent.send(UiEvent.Failure(UiText.DynamicString("User not logged in")))
            }
            return
        }

        if (currentState.title.isBlank() || currentState.category.isBlank()) {
            viewModelScope.launch {
                _uiEvent.send(UiEvent.Failure(UiText.DynamicString("Title and Category are required")))
            }
            return
        }

        if (currentState.selectedLatitude == null || currentState.selectedLongitude == null) {
            viewModelScope.launch {
                _uiEvent.send(UiEvent.Failure(UiText.DynamicString("Please select a location.")))
            }
            return
        }

        if(currentState.images.size == 0) {
            viewModelScope.launch {
                _uiEvent.send(UiEvent.Failure(UiText.DynamicString("Please add at least one image.")))
            }
            return
        }

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                val mainImageFile = UriToFileHelper.getFile(context, currentState.images[currentState.mainImageIndex])

                val galleryFiles = currentState.images.filterIndexed { index, _ ->
                    index != currentState.mainImageIndex
                }.map { uri ->
                    UriToFileHelper.getFile(context, uri)
                }
                val priceValue = currentState.price.toDoubleOrNull() ?: 0.0

                val newPost = OutgoingServicePost(
                    companyId = if (currentState.postAsCompany) currentState.companyId else null,
                    title = currentState.title,
                    category = currentState.category,
                    description = currentState.description,
                    price = priceValue,
                    type = if (currentState.isProvider) PostType.OFFER else PostType.REQUEST,
                    latitude = currentState.selectedLatitude,
                    longitude = currentState.selectedLongitude
                )

                servicePostUseCases.createServicePost(newPost, mainImageFile, galleryFiles)
                    .onSuccess {
                        _state.value = CreatePostState()
                        _uiEvent.send(UiEvent.Success)
                    }
                    .onFailure { e ->
                        _uiEvent.send(UiEvent.Failure(UiText.DynamicString(e.message ?: "Failed to create post")))
                    }

            } catch (e: Exception) {
                _uiEvent.send(UiEvent.Failure(UiText.DynamicString(e.message ?: "Unknown error")))
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}