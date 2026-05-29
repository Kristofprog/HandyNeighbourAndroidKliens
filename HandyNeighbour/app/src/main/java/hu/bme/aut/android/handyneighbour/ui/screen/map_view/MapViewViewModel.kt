package hu.bme.aut.android.handyneighbour.ui.screen.map_view

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import hu.bme.aut.android.handyneighbour.data.auth.SessionManager
import hu.bme.aut.android.handyneighbour.data.network.StompManager
import hu.bme.aut.android.handyneighbour.domain.model.message.MessageStatus
import hu.bme.aut.android.handyneighbour.domain.model.message.OutgoingMessage
import hu.bme.aut.android.handyneighbour.domain.model.servicepost.ServicePost
import hu.bme.aut.android.handyneighbour.domain.usecases.chat.AllChatUseCases
import hu.bme.aut.android.handyneighbour.domain.usecases.servicepost.AllServicePostUseCases
import jakarta.inject.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class MapViewViewModel @Inject constructor(
    private val servicePostUseCases: AllServicePostUseCases,
    private val chatUseCases: AllChatUseCases,
    private val sessionManager: SessionManager,
    private val stompManager: StompManager
) : ViewModel() {

    private val _state = MutableStateFlow<MapViewState>(MapViewState.Loading)
    val state = _state.asStateFlow()

    // Internal data stores
    private var initialPosts = listOf<ServicePost>()
    private var liveUpdates = mutableMapOf<String, ServicePost>()

    // View Params
    private var currentLat = 47.4979
    private var currentLng = 19.0402
    private var currentRadiusKm = 5.0

    init {
        loadInitialData()
        observeSocketData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _state.value = MapViewState.Loading

            // Get Initial Data
            servicePostUseCases.getAllServicePosts().onSuccess { posts ->
                println("DEBUG: Posts loaded: ${posts.size}")
                initialPosts = posts
                updateMergedAndFilteredState()
            }.onFailure { e ->
                println("DEBUG: Load failed: ${e.message}")
                _state.value = MapViewState.Error(e)
            }
        }
    }

    private fun observeSocketData() {
        viewModelScope.launch {
            stompManager.posts.collect { newPost ->
                onSocketPostReceived(newPost)
            }
        }
    }

    //When a new post arrives via WebSocket
    fun onSocketPostReceived(post: ServicePost) {
        val currentUserId = sessionManager.user.value?.id
        if (post.ownerId != currentUserId) {
            liveUpdates[post.id] = post
            updateMergedAndFilteredState()
        }
    }

    //Recalculates the filtered posts when the map is idle
    fun onMapIdle(lat: Double, lng: Double, radiusKm: Double) {
        currentLat = lat
        currentLng = lng
        currentRadiusKm = radiusKm
        updateMergedAndFilteredState()
    }

    //To store the last known max price
    private var lastKnownDataMax = 0f
    //Merges initialPosts and liveUpdates, applies filters
    private fun updateMergedAndFilteredState() {
        val currentState = state.value as? MapViewState.Success
        val currentUserId = sessionManager.user.value?.id

        //Merge
        val postMap = initialPosts.associateBy { it.id }.toMutableMap()
        postMap.putAll(liveUpdates)
        val allPosts = postMap.values.toList()

        //Max price
        val detectedMaxPrice = allPosts.maxOfOrNull { it.price.toFloat() } ?: 1000f
        val roundedDataMax = (kotlin.math.ceil(detectedMaxPrice / 1000.0) * 1000).toFloat().coerceAtLeast(1000f)
        var selectionRange = currentState?.priceRange ?: 0f..1000000f

        if (roundedDataMax > lastKnownDataMax) {
            // New more expensive post arrived, pushing the thumb
            selectionRange = selectionRange.start..roundedDataMax
            lastKnownDataMax = roundedDataMax
        }

        //Filter
        val filtered = allPosts.filter { post ->
            val distance = calculateDistance(currentLat, currentLng, post.latitude, post.longitude)
            val isInRadius = distance <= (currentRadiusKm * 1000)
            val isNotMine = post.ownerId != currentUserId

            val currentFilterType = currentState?.filterType ?: "ALL"
            val currentCategory = currentState?.filterCategory ?: "ALL"
            val range = currentState?.priceRange ?: 0f..1000000f

            val matchesType = currentFilterType == "ALL" || post.type.name == currentFilterType
            val matchesCategory = currentCategory == "ALL" || post.category == currentCategory
            val matchesPrice = post.price.toFloat() >= range.start && post.price.toFloat() <= range.endInclusive

            if (!(isInRadius && isNotMine && matchesType && matchesCategory && matchesPrice)) {
                println("""
                        DEBUG: Rejecting Post ${post.id}
                        - Radius: $isInRadius (Dist: $distance)
                        - Mine: $isNotMine
                        - Type: $matchesType (Post: ${post.type.name}, Filter: $currentFilterType)
                        - Category: $matchesCategory (Post: ${post.category}, Filter: $currentCategory)
                        - Price: $matchesPrice (Price: ${post.price}, Range: $range)
                        """.trimIndent())
            }

            isInRadius && isNotMine && matchesType && matchesCategory && matchesPrice
        }

        _state.value = (currentState ?: MapViewState.Success(posts = emptyList())).copy(
            posts = filtered,
            availableCategories = allPosts.map { it.category }.distinct().sorted(),
            maxPrice = roundedDataMax,
            priceRange = selectionRange
        )
    }

    fun onEvent(event: MapViewEvent) {
        val currentState = _state.value as? MapViewState.Success ?: return
        when (event) {
            is MapViewEvent.SelectMarker -> _state.value = currentState.copy(selectedPost = event.post)
            is MapViewEvent.ViewDetails -> _state.value = currentState.copy(viewingPost = event.post)
            is MapViewEvent.ToggleFilter -> _state.value = currentState.copy(isFilterOpen = !currentState.isFilterOpen)
            is MapViewEvent.DismissPost -> _state.value = currentState.copy(selectedPost = null)
            is MapViewEvent.DismissViewDetails -> _state.value = currentState.copy(viewingPost = null)
            is MapViewEvent.Refresh -> loadInitialData()
            is MapViewEvent.UpdateFilters -> {
                _state.value = currentState.copy(
                    filterType = event.type ?: currentState.filterType,
                    filterCategory = event.category ?: currentState.filterCategory,
                    priceRange = event.priceRange ?: currentState.priceRange
                )
                updateMergedAndFilteredState()
            }
            is MapViewEvent.SendMessage -> { sendMessage(event.message, event.post) }
        }
    }

    //Helper to calculate distance in meters
    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val results = FloatArray(1)
        android.location.Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0]
    }

    private fun sendMessage(content: String, post: ServicePost) {
        viewModelScope.launch {
            _state.update { (it as MapViewState.Success).copy(isSending = true) }

            try {
                val conversationId = chatUseCases.getConversationWithUser(post.ownerId).getOrNull()

                stompManager.sendMessage(
                    OutgoingMessage(
                        conversationId = conversationId,
                        postId = post.id,
                        content = content,
                        imageUrl = null,
                        status = MessageStatus.SENT
                    )
                )

                //Update UI success state
                _state.update { (it as MapViewState.Success).copy(isSending = false, sendSuccess = true) }

                //Auto-reset success message after 3 seconds
                delay(3000)
                _state.update { (it as MapViewState.Success).copy(sendSuccess = false) }

            } catch (e: Exception) {
                _state.update { (it as MapViewState.Success).copy(isSending = false) }
            }
        }
    }
}
