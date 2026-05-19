package com.example.appsourciingm.data.model

data class Candidat(
    val id: Int? = null,
    val firstName: String = "",
    val lastName: String = "",
    val profil: String? = null,
    val dateDisponibilite: String? = null,
    val experience: String? = null,
    val pru: Double? = null,
    // @OneToMany ( relation candidat avec link , relation candidat avec Proposition )

)