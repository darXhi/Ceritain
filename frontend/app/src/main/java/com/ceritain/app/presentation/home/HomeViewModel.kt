package com.ceritain.app.presentation.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ceritain.app.core.utils.DateFormatter
import com.ceritain.app.data.model.Appointment
import com.ceritain.app.data.model.Article
import com.ceritain.app.data.model.User
import com.ceritain.app.data.repository.ArticleRepository
import com.ceritain.app.data.repository.AuthRepository
import com.ceritain.app.data.repository.NotificationRepository
import com.ceritain.app.data.repository.ScheduleRepository
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class HomeViewModel(
    private val authRepository: AuthRepository,
    private val scheduleRepository: ScheduleRepository,
    private val articleRepository: ArticleRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _greetingMessage = MutableLiveData<String>()
    val greetingMessage: LiveData<String> = _greetingMessage

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _upcomingAppointment = MutableLiveData<Appointment?>()
    val upcomingAppointment: LiveData<Appointment?> = _upcomingAppointment

    private val _roomAvailability = MutableLiveData<Pair<Boolean, String>>()
    val roomAvailability: LiveData<Pair<Boolean, String>> = _roomAvailability

    private val _articles = MutableLiveData<List<Article>>()
    val articles: LiveData<List<Article>> = _articles

    private val _unreadNotifCount = MutableLiveData<Int>()
    val unreadNotifCount: LiveData<Int> = _unreadNotifCount

    private val _dailyMotivation = MutableLiveData<String>()
    val dailyMotivation: LiveData<String> = _dailyMotivation

    init {
        loadData()
    }

    fun loadData() {
        _greetingMessage.value = DateFormatter.getGreetingMessage()
        _dailyMotivation.value = "Tidak apa-apa jika hari ini kamu belum baik-baik saja. Kamu tetap berharga dan berhak merasa tenang."

        viewModelScope.launch {
            authRepository.getLoggedInUser().collectLatest { loggedUser ->
                _user.value = loggedUser
            }
        }

        viewModelScope.launch {
            scheduleRepository.getUpcomingAppointment().collectLatest { appointment ->
                _upcomingAppointment.value = appointment
                if (appointment != null) {
                    val availability = DateFormatter.isRoomOpen(appointment.date, appointment.timeSlot)
                    _roomAvailability.value = availability
                }
            }
        }

        viewModelScope.launch {
            articleRepository.getArticles().collectLatest { articleList ->
                _articles.value = articleList
            }
        }

        viewModelScope.launch {
            notificationRepository.getUnreadCount().collectLatest { count ->
                _unreadNotifCount.value = count
            }
        }
    }
}
