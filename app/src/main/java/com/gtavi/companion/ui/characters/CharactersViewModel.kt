package com.gtavi.companion.ui.characters

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtavi.companion.core.auth.AuthHelper
import com.gtavi.companion.core.data.model.Character
import com.gtavi.companion.core.data.repository.CharacterRepository
import com.gtavi.companion.core.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CharactersUiState(
    val characters: List<Character> = emptyList(),
    val isPro: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class CharactersViewModel @Inject constructor(
    private val characterRepository: CharacterRepository,
    private val userRepository: UserRepository,
    private val authHelper: AuthHelper
) : ViewModel() {

    private val _uiState = MutableStateFlow(CharactersUiState())
    val uiState: StateFlow<CharactersUiState> = _uiState.asStateFlow()

    init {
        observeCharacters()
        observeUser()
    }

    private fun observeCharacters() {
        viewModelScope.launch {
            characterRepository.getAllCharacters().collect { chars ->
                _uiState.update { it.copy(characters = chars, isLoading = false) }
            }
        }
    }

    private fun observeUser() {
        val uid = authHelper.currentUid ?: return
        viewModelScope.launch {
            userRepository.observeUserById(uid).collect { user ->
                _uiState.update { it.copy(isPro = user?.isPro ?: false) }
            }
        }
    }
}
