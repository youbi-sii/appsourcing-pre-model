package com.example.appsourciingm.data.model

data class Besoin( // une data classe qui contient les memes attributs que le DTO besoin
    val id: Int? = null,
    val libelle: String = "",
    val projet: String = "",
    val precision: String? = null,
    val owner: String? = null,
    val dateCreation: String? = null,
    val pru: Double? = null,
    val nbrExperience: String? = null,
    val priorite: Referentiel? = null,
    val status: Referentiel? = null,
    val site: Referentiel? = null
)

data class Referentiel(
    val id: Int,
    val code: String? = null,
    val libelle: String = "",
    val active: Boolean = true
)

data class RefStatus(
    val id: Int,
    val libelle: String
)
