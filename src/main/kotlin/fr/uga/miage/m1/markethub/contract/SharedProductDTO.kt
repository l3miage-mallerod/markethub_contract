package fr.uga.miage.m1.markethub.contract

// finalPrice : prix après les promotions automatiques du vendeur (égal à price s'il n'y en a pas)
data class SharedProductDTO(
    val id: Long,
    val name: String,
    val description: String?,
    val price: Double,
    val finalPrice: Double?,
    val category: SharedCategoryDTO?
)
