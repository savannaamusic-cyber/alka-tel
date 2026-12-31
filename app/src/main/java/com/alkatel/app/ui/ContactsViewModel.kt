package com.alkatel.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alkatel.app.data.ContactFilters
import com.alkatel.app.data.ContactItem
import com.alkatel.app.data.ContactsRepository
import com.alkatel.app.data.DeletionReport
import com.alkatel.app.data.NumberGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactsUiState(
    val isLoading: Boolean = false,
    val allContacts: List<ContactItem> = emptyList(),
    val filteredContacts: List<ContactItem> = emptyList(),
    val filterDescription: String = "",
    val selectedRawIds: Set<Long> = emptySet(),
    val errorMessage: String? = null,
    val statusMessage: String? = null,
    val lastDeletionReport: DeletionReport? = null,
    val isDeleting: Boolean = false
) {
    val selectedContacts: List<ContactItem>
        get() = filteredContacts.filter { it.rawContactId in selectedRawIds }
}

class ContactsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ContactsRepository(application.applicationContext)

    private val _state = MutableStateFlow(ContactsUiState())
    val state: StateFlow<ContactsUiState> = _state.asStateFlow()

    fun refresh() {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val contacts = repository.loadContacts()
                _state.update { current ->
                    val stillPresent = contacts.map { it.rawContactId }.toSet()
                    current.copy(
                        isLoading = false,
                        allContacts = contacts,
                        filteredContacts = current.filteredContacts
                            .filter { it.rawContactId in stillPresent },
                        selectedRawIds = current.selectedRawIds
                            .filter { it in stillPresent }.toSet(),
                        statusMessage = "${contacts.size} مخاطب از این گوشی بارگذاری شد."
                    )
                }
            } catch (e: SecurityException) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "برای خواندن مخاطب‌ها، دسترسی مخاطب لازم است."
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "بارگذاری مخاطب‌ها ممکن نشد: ${e.message ?: "خطای نامشخص"}"
                    )
                }
            }
        }
    }

    fun applyCountryCodeFilter(input: String) {
        val codes = ContactFilters.parseCountryCodes(input)
        if (codes.isEmpty()) {
            _state.update {
                it.copy(errorMessage = "دست‌کم یک کد کشور وارد کن؛ مثلاً +44 یا +98.")
            }
            return
        }
        val matches = _state.value.allContacts.filter {
            ContactFilters.matchesCountryCodes(it, codes)
        }
        _state.update {
            it.copy(
                filteredContacts = matches,
                filterDescription = "کد کشور: " + codes.joinToString("، ") { code ->
                        val digits = code.filter { it.isDigit() }.toIntOrNull()
                        if (digits != null) "${NumberGenerator.flagForCallingCode(digits)} $code" else code
                    },
                selectedRawIds = emptySet(),
                errorMessage = null,
                lastDeletionReport = null,
                statusMessage = "${matches.size} مخاطب منطبق پیدا شد."
            )
        }
    }

    fun applyKeywordFilter(input: String) {
        val keywords = ContactFilters.parseKeywords(input)
        if (keywords.isEmpty()) {
            _state.update {
                it.copy(errorMessage = "دست‌کم یک کلمه کلیدی وارد کن؛ مثلاً unknown یا spam.")
            }
            return
        }
        val matches = _state.value.allContacts.filter {
            ContactFilters.matchesKeywords(it, keywords)
        }
        _state.update {
            it.copy(
                filteredContacts = matches,
                filterDescription = "کلمه کلیدی: ${keywords.joinToString("، ")}",
                selectedRawIds = emptySet(),
                errorMessage = null,
                lastDeletionReport = null,
                statusMessage = "${matches.size} مخاطب منطبق پیدا شد."
            )
        }
    }

    fun toggleSelection(rawContactId: Long) {
        _state.update { current ->
            val selected = current.selectedRawIds.toMutableSet()
            if (!selected.add(rawContactId)) selected.remove(rawContactId)
            current.copy(selectedRawIds = selected)
        }
    }

    fun selectAllFiltered() {
        _state.update { current ->
            current.copy(
                selectedRawIds = current.filteredContacts.map { it.rawContactId }.toSet()
            )
        }
    }

    fun clearSelection() {
        _state.update { it.copy(selectedRawIds = emptySet()) }
    }

    fun deleteSelected() {
        val toDelete = _state.value.selectedContacts
        if (toDelete.isEmpty() || _state.value.isDeleting) return
        _state.update { it.copy(isDeleting = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val report = repository.deleteContacts(toDelete)
                val deletedIds = report.results
                    .filter { it.success }
                    .map { it.contact.rawContactId }
                    .toSet()
                _state.update { current ->
                    current.copy(
                        isDeleting = false,
                        lastDeletionReport = report,
                        allContacts = current.allContacts
                            .filter { it.rawContactId !in deletedIds },
                        filteredContacts = current.filteredContacts
                            .filter { it.rawContactId !in deletedIds },
                        selectedRawIds = current.selectedRawIds - deletedIds,
                        statusMessage = "${report.successCount} مخاطب حذف شد" +
                            if (report.failureCount > 0) {
                                " و حذف ${report.failureCount} مخاطب ناموفق بود."
                            } else {
                                "."
                            }
                    )
                }
            } catch (e: SecurityException) {
                _state.update {
                    it.copy(
                        isDeleting = false,
                        errorMessage = "برای حذف مخاطب‌ها، دسترسی مخاطب لازم است."
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isDeleting = false,
                        errorMessage = "حذف ناموفق بود: ${e.message ?: "خطای نامشخص"}"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _state.update { it.copy(errorMessage = null, statusMessage = null) }
    }
}
