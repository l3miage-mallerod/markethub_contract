package fr.uga.miage.m1.markethub.contract

// L'identifiant d'un produit est répété autant de fois que la quantité commandée
data class SharedCreateOrderRequest(
    val productIds: List<Long>
)
