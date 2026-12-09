package fr.uga.miage.m1.markethub.contract

// status : nom d'un SharedOrderStatus, date : texte au format ISO-8601 (ex. 2026-12-09T10:15:30Z)
data class SharedOrderDTO(
    val id: Long,
    val status: String,
    val date: String,
    val price: Double
)
