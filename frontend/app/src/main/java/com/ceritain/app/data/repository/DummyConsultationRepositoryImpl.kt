package com.ceritain.app.data.repository

import com.ceritain.app.core.constants.AppConstants
import com.ceritain.app.core.network.NetworkResult
import com.ceritain.app.data.model.Appointment
import com.ceritain.app.data.model.Doctor
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class DummyConsultationRepositoryImpl(
    private val scheduleRepository: ScheduleRepository
) : ConsultationRepository {

    private val doctorsList = MutableStateFlow(
        listOf(
            Doctor(
                id = "doc_1",
                name = "dr. Amanda Sp.KJ",
                title = "Spesialis Kedokteran Jiwa (Psikiater)",
                category = "Kecemasan",
                experienceYears = 8,
                rating = 4.9,
                reviewCount = 142,
                price = 150000L,
                photoUrl = "https://images.unsplash.com/photo-1559839734-2b71ea197ec2?w=500",
                bio = "dr. Amanda berpengalaman mendampingi pasien yang mengalami gangguan kecemasan, serangan panik, depresi ringan hingga sedang, serta manajemen stres kerja.",
                education = listOf(
                    "Spesialis Kedokteran Jiwa, Universitas Indonesia (2016)",
                    "Sarjana Kedokteran, Universitas Indonesia (2012)"
                ),
                certifications = listOf(
                    "Sertifikat Terapi Perilaku Kognitif (CBT) - Simulation",
                    "Anggota Perhimpunan Dokter Spesialis Kedokteran Jiwa Indonesia (PDSKJI)"
                ),
                languages = listOf("Bahasa Indonesia", "English"),
                availableDates = listOf("2026-12-07", "2026-12-08", "2026-12-09"),
                availableTimeSlots = listOf("09:00 - 10:00", "11:00 - 12:00", "14:00 - 15:00", "19:00 - 20:00")
            ),
            Doctor(
                id = "doc_2",
                name = "dr. Budi Santoso M.Psi",
                title = "Psikolog Klinis Utama",
                category = "Depresi",
                experienceYears = 10,
                rating = 4.8,
                reviewCount = 98,
                price = 175000L,
                photoUrl = "https://images.unsplash.com/photo-1622253692010-333f2da6031d?w=500",
                bio = "Fokus pada konseling depresi, masalah emosi, trauma masa lalu, dan penerimaan diri. Menggunakan pendekatan mindfulness-based therapy.",
                education = listOf(
                    "Magister Psikologi Klinis, Universitas Gadjah Mada (2014)",
                    "Sarjana Psikologi, Universitas Gadjah Mada (2010)"
                ),
                certifications = listOf(
                    "Mindfulness Practitioner Certificate - Simulation",
                    "Himpunan Psikologi Indonesia (HIMPSI)"
                ),
                languages = listOf("Bahasa Indonesia"),
                availableDates = listOf("2026-12-07", "2026-12-08"),
                availableTimeSlots = listOf("10:00 - 11:00", "13:00 - 14:00", "16:00 - 17:00")
            ),
            Doctor(
                id = "doc_3",
                name = "dr. Citra Lestari Sp.KJ",
                title = "Psikiater & Konsultan Konseling",
                category = "Stres",
                experienceYears = 6,
                rating = 4.9,
                reviewCount = 115,
                price = 160000L,
                photoUrl = "https://images.unsplash.com/photo-1594824813572-c866d925d30c?w=500",
                bio = "Membantu menangani stres berat, burnout kerja, gangguan tidur (insomnia), dan perubahan emosi mendadak.",
                education = listOf(
                    "Spesialis Kedokteran Jiwa, Universitas Airlangga (2018)"
                ),
                certifications = listOf(
                    "Certified Stress Management Specialist - Simulation"
                ),
                languages = listOf("Bahasa Indonesia", "English"),
                availableDates = listOf("2026-12-07", "2026-12-09"),
                availableTimeSlots = listOf("08:00 - 09:00", "15:00 - 16:00", "20:00 - 21:00")
            ),
            Doctor(
                id = "doc_4",
                name = "dr. Dimas Prasetya M.Psi",
                title = "Psikolog Hubungan & Keluarga",
                category = "Relationship",
                experienceYears = 7,
                rating = 4.7,
                reviewCount = 86,
                price = 140000L,
                photoUrl = "https://images.unsplash.com/photo-1537368910025-700350fe46c7?w=500",
                bio = "Spesialisasi konseling hubungan interpersonal, konflik pasangan, komunikasi keluarga, serta masalah kepercayaan diri.",
                education = listOf(
                    "Magister Psikologi, Universitas Padjadjaran (2017)"
                ),
                certifications = listOf(
                    "Certified Couples Counselor - Simulation"
                ),
                languages = listOf("Bahasa Indonesia"),
                availableDates = listOf("2026-12-08", "2026-12-10"),
                availableTimeSlots = listOf("11:00 - 12:00", "14:00 - 15:00")
            ),
            Doctor(
                id = "doc_5",
                name = "dr. Evelyn Wijaya Sp.KJ",
                title = "Psikiater Trauma & Kebangkitan Diri",
                category = "Trauma",
                experienceYears = 12,
                rating = 5.0,
                reviewCount = 210,
                price = 200000L,
                photoUrl = "https://images.unsplash.com/photo-1551836022-d5d88e9218df?w=500",
                bio = "Pendampingan penyembuhan trauma psikologis, PTSD, duka mendalam (grief), dan pemulihan kesehatan mental secara menyeluruh.",
                education = listOf(
                    "Spesialis Kedokteran Jiwa, Universitas Indonesia (2012)"
                ),
                certifications = listOf(
                    "EMDR Trauma Therapist Certification - Simulation"
                ),
                languages = listOf("Bahasa Indonesia", "English", "Mandarin"),
                availableDates = listOf("2026-12-07", "2026-12-08", "2026-12-11"),
                availableTimeSlots = listOf("09:00 - 10:00", "13:00 - 14:00", "18:00 - 19:00")
            )
        )
    )

    override fun getDoctors(query: String?, category: String?): Flow<List<Doctor>> {
        return doctorsList.map { list ->
            list.filter { doc ->
                val matchesCategory = category.isNullOrEmpty() || category == "Semua" || doc.category.equals(category, ignoreCase = true)
                val matchesQuery = query.isNullOrEmpty() || doc.name.contains(query, ignoreCase = true) ||
                        doc.title.contains(query, ignoreCase = true) || doc.category.contains(query, ignoreCase = true)
                matchesCategory && matchesQuery
            }
        }
    }

    override fun getDoctorById(doctorId: String): Flow<Doctor?> {
        return doctorsList.map { list -> list.find { it.id == doctorId } }
    }

    override suspend fun bookAppointment(
        doctorId: String,
        date: String,
        timeSlot: String,
        method: String,
        paymentMethod: String
    ): NetworkResult<Appointment> {
        delay(1500) // Simulate payment process network request

        val doctor = doctorsList.value.find { it.id == doctorId }
            ?: return NetworkResult.Error("Dokter tidak ditemukan")

        val appFee = AppConstants.APP_FEE
        val totalPrice = doctor.price + appFee

        val newAppointment = Appointment(
            id = "apt_${System.currentTimeMillis()}",
            doctorId = doctor.id,
            doctorName = doctor.name,
            doctorPhotoUrl = doctor.photoUrl,
            doctorSpecialty = doctor.title,
            date = date,
            timeSlot = timeSlot,
            method = method,
            doctorPrice = doctor.price,
            appFee = appFee,
            totalPrice = totalPrice,
            paymentStatus = AppConstants.PAYMENT_SUCCESS,
            appointmentStatus = AppConstants.STATUS_UPCOMING
        )

        // Mark slot as booked in doctor list
        val updatedDoctors = doctorsList.value.map { doc ->
            if (doc.id == doctorId) {
                val updatedSlots = doc.availableTimeSlots.filter { it != timeSlot }
                doc.copy(availableTimeSlots = updatedSlots)
            } else doc
        }
        doctorsList.value = updatedDoctors

        // Add to Schedule repository
        scheduleRepository.addAppointment(newAppointment)

        return NetworkResult.Success(newAppointment)
    }
}
