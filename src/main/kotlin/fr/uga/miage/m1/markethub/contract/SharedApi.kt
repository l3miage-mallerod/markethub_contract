package fr.uga.miage.m1.markethub.contract

// Chemins relatifs à l'URL de base que chaque équipe communique aux autres (ex. http://10.0.22.241:8080/partner)
object SharedApi {
    const val PARTNER_CODE_HEADER = "X-Partner-Code"

    const val PRODUCTS = "/products"
    const val PRODUCT = "/product/{productId}"
    const val ORDER = "/orders/{orderId}"
    const val CREATE_ORDER = "/orders/create-order"
}
