package com.ceritain.app.presentation.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.Intent
import android.net.Uri
import android.graphics.drawable.GradientDrawable
import android.widget.TextView
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.bumptech.glide.Glide
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.lifecycle.ViewModelProvider
import com.ceritain.app.core.preferences.UserPreferences
import com.ceritain.app.core.preferences.SecureTokenStore
import com.ceritain.app.presentation.profile.ProfilePhoto
import com.ceritain.app.data.repository.DummyArticleRepositoryImpl
import com.ceritain.app.data.repository.RailwayAuthRepository
import com.ceritain.app.data.repository.DummyNotificationRepositoryImpl
import com.ceritain.app.data.repository.DummyScheduleRepositoryImpl
import com.ceritain.app.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var viewModel: HomeViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, state: Bundle?) {
        super.onViewCreated(view, state)
        val prefs = UserPreferences.getInstance(requireContext())
        val schedule = DummyScheduleRepositoryImpl()
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T =
                HomeViewModel(
                    RailwayAuthRepository(prefs, SecureTokenStore(requireContext())), schedule,
                    DummyArticleRepositoryImpl(), DummyNotificationRepositoryImpl()
                ) as T
        }
        viewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]
        viewModel.greetingMessage.observe(viewLifecycleOwner) { binding.tvGreeting.text = "REFLEKSI ${it.removePrefix("Selamat ").uppercase()}" }
        viewModel.user.observe(viewLifecycleOwner) { binding.tvName.text = "Halo, ${it?.fullName?.substringBefore(" ") ?: "Sarah"} ✨" }
        viewModel.upcomingAppointment.observe(viewLifecycleOwner) { appointment ->
            binding.tvAppointment.text = appointment?.doctorName ?: "Belum ada jadwal konsultasi"
            binding.tvAppointmentDetails.text = appointment?.let { "${it.timeSlot.substringBefore(" -")} WIB" } ?: ""
            binding.tvAppointmentMethod.text = appointment?.method ?: ""
        }
        viewModel.dailyMotivation.observe(viewLifecycleOwner) { binding.tvDailyMotivation.text = it }
        viewModel.articles.observe(viewLifecycleOwner) { articles ->
            binding.articleContainer.removeAllViews()
            articles.take(2).forEach { article ->
                val card = layoutInflater.inflate(com.ceritain.app.R.layout.item_article, binding.articleContainer, false)
                card.findViewById<TextView>(com.ceritain.app.R.id.tv_category).text = article.category
                card.findViewById<TextView>(com.ceritain.app.R.id.tv_title).text = article.title
                card.findViewById<TextView>(com.ceritain.app.R.id.tv_read_time).text = article.readTime
                Glide.with(this).load(article.imageUrl)
                    .into(card.findViewById<ImageView>(com.ceritain.app.R.id.iv_article_thumb))
                binding.articleContainer.addView(card)
            }
        }
        val moods = listOf(
            binding.moodHappy to "Hari ini terasa menyenangkan.",
            binding.moodCalm to "Nikmati ketenteraman dan keheningan saat ini.",
            binding.moodTired to "Beristirahat sejenak juga bagian dari merawat diri.",
            binding.moodAnxious to "Tarik napas perlahan. Kamu tidak sendirian.",
            binding.moodSad to "Perasaanmu valid. Beri dirimu ruang untuk merasakannya."
        )
        fun selectMood(selected: TextView, message: String) {
            moods.forEach { (view, _) ->
                val active = view === selected
                view.background = GradientDrawable().apply {
                    cornerRadius = 16f * resources.displayMetrics.density
                    setColor(ContextCompat.getColor(requireContext(), if (active) com.ceritain.app.R.color.primary else com.ceritain.app.R.color.mood_background))
                }
                view.setTextColor(ContextCompat.getColor(requireContext(), if (active) com.ceritain.app.R.color.on_action else com.ceritain.app.R.color.text_primary))
            }
            binding.tvMoodFeedback.text = message
            binding.tvSelectedMood.text = "${selected.text.toString().substringAfter('\n')} Dipilih"
        }
        moods.forEach { (view, message) -> view.setOnClickListener { selectMood(view, message) } }
        selectMood(binding.moodCalm, moods[1].second)
        binding.btnEmergency.setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:119")))
        }
        binding.notificationShortcut.setOnClickListener { findNavController().navigate(com.ceritain.app.R.id.notificationFragment) }
        binding.profileShortcut.setOnClickListener { findNavController().navigate(com.ceritain.app.R.id.profileFragment) }
        binding.tvAppointment.setOnClickListener { findNavController().navigate(com.ceritain.app.R.id.appointmentDetailFragment) }
        binding.seeAllSchedule.setOnClickListener { findNavController().navigate(com.ceritain.app.R.id.scheduleFragment) }
        binding.enterConsultationRoom.setOnClickListener { findNavController().navigate(com.ceritain.app.R.id.consultationRoomFragment) }
    }

    override fun onDestroyView() { _binding = null; super.onDestroyView() }

    override fun onResume() {
        super.onResume()
        ProfilePhoto.show(binding.profileShortcut)
    }
}
