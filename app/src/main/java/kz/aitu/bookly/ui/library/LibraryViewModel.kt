package kz.aitu.bookly.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kz.aitu.bookly.domain.repository.UserContentRepository
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    userContentRepository: UserContentRepository
) : ViewModel() {

    val savedBooks = userContentRepository.getSavedBooks()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())
}