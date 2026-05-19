package com.example.appsourciingm.data.model

import com.google.gson.annotations.SerializedName

/**
 * Pourquoi cette modification : 
 * J'ai passé le champ 'Id' en minuscule 'id' et ajouté @SerializedName pour garantir 
 * le mapping avec le JSON du backend. J'ai aussi rendu 'candidat' optionnel car 
 * le DTO 'PropositionResponse' pourrait ne pas envoyer l'objet complet.
 */
data class Propositions (
    @SerializedName("id")
    val id: Int? = null,
    val candidat: Candidat? = null,
    val dateProposition: String? = null,
    val delaiReponse: String? = null,
    val datePropale: String? = null,
    val dateDemarrage: String? = null,
    val statutQualifId: Long? = null,
    val statutQualif: String? = null,
    val candidatName: String? = null,
    val besoinLibelle: String? = null
)
