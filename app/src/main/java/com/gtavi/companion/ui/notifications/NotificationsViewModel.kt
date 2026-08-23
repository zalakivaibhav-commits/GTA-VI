package com.gtavi.companion.ui.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gtavi.companion.core.auth.AuthHelper
import com.gtavi.companion.core.data.model.AppNotification
import com.gtavi.companion.core.data.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val authHelper: AuthHelper
) : ViewModel() {

    private val _notifications = MutableStateFlow<List<AppNotification>>(emptyList())
    val notifications: StateFlow<List<AppNotification>> = _notifications.asStateFlow()

    init {
        val uid = authHelper.currentUid
        if (uid != null) {
            viewModelScope.launch {
                notificationRepository.getNotifications(uid).collect { notifs ->
                    _notifications.value = notifs
                }
            }
        }
    }

    fun markAsRead(notifId: String) {
        val uid = authHelper.currentUid ?: return
        viewModelScope.launch {
            notificationRepository.markAsRead(uid, notifId)
        }
    }
}
