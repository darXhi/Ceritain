package com.ceritain.app.data.repository

import com.ceritain.app.data.model.Article
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class DummyArticleRepositoryImpl : ArticleRepository {

    private val articlesFlow = MutableStateFlow(
        listOf(
            Article(
                id = "art_1",
                title = "Cara Mengelola Kecemasan Saat Menghadapi Tekanan Kerja",
                category = "Mengelola Kecemasan",
                readTime = "5 mnt baca",
                imageUrl = "https://images.unsplash.com/photo-1506126613408-eca07ce68773?w=500",
                content = "Kecemasan di tempat kerja adalah hal yang umum dialami oleh profesional muda. Ketika rasa cemas datang, mulailah dengan menarik napas dalam-dalam, mengidentifikasi faktor pemicu (trigger), dan membagi tugas besar menjadi langkah-langkah kecil yang dapat diselesaikan satu per satu. Jangan ragu berkonsultasi dengan profesional jika rasa cemas mulai mengganggu fungsi harian Anda.",
                author = "Tim Edukasi Ceritain",
                date = "5 Des 2026"
            ),
            Article(
                id = "art_2",
                title = "5 Langkah Praktis Mengatasi Stres Berlebihan",
                category = "Mengatasi Stres",
                readTime = "4 mnt baca",
                imageUrl = "https://images.unsplash.com/photo-1544367567-0f2fcb009e0b?w=500",
                content = "Stres berlebihan dapat berdampak negatif pada kesehatan fisik dan mental. Lima langkah efektif untuk meredakannya: 1) Istirahat dari media sosial, 2) Melakukan olahraga ringan 15 menit, 3) Menuliskan emosi pada jurnal, 4) Berbicara dengan teman terdekat, 5) Tidur cukup 7-8 jam per malam.",
                author = "dr. Amanda Sp.KJ",
                date = "3 Des 2026"
            ),
            Article(
                id = "art_3",
                title = "Pentingnya Istirahat Emosional dan Mental",
                category = "Pentingnya Istirahat",
                readTime = "6 mnt baca",
                imageUrl = "https://images.unsplash.com/photo-1518241353330-0f7941c2d9b5?w=500",
                content = "Tidur fisik hanyalah salah satu bentuk istirahat. Kita juga membutuhkan istirahat mental dari informasi yang terus-menerus dan istirahat emosional dari tuntutan menyenangkan orang lain. Berikan ruang bagi diri Anda untuk tidak melakukan apa-apa tanpa rasa bersalah.",
                author = "dr. Budi Santoso M.Psi",
                date = "1 Des 2026"
            ),
            Article(
                id = "art_4",
                title = "Mengenali Tanda-tanda Burnout Sebelum Terlambat",
                category = "Mengenali Burnout",
                readTime = "5 mnt baca",
                imageUrl = "https://images.unsplash.com/photo-1499209974431-9dac3ada00d7?w=500",
                content = "Burnout ditandai oleh kelelahan emosional yang kronis, perasaan cinis terhadap pekerjaan, dan menurunnya efektivitas diri. Mengenali sinyal tubuh sejak dini adalah kunci utama pencegahan.",
                author = "Tim Psikologi Ceritain",
                date = "28 Nov 2026"
            ),
            Article(
                id = "art_5",
                title = "Menjaga Kesehatan Mental di Era Serba Cepat",
                category = "Menjaga Kesehatan Mental",
                readTime = "4 mnt baca",
                imageUrl = "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?w=500",
                content = "Menjaga batas yang sehat (boundaries), melatih kesadaran penuh (mindfulness), serta merawat hubungan sosial yang positif adalah investasi jangka panjang untuk kesejahteraan jiwa kita.",
                author = "Tim Edukasi Ceritain",
                date = "25 Nov 2026"
            )
        )
    )

    override fun getArticles(): Flow<List<Article>> = articlesFlow

    override fun getArticleById(id: String): Flow<Article?> {
        return articlesFlow.map { list -> list.find { it.id == id } }
    }
}
