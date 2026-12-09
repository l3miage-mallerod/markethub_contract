# markethub_contract

DTO et endpoints du contrat commun entre les équipes MarketHub, publiés avec [JitPack](https://jitpack.io).

## Installation

Maven :

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.l3miage-mallerod</groupId>
    <artifactId>markethub_contract</artifactId>
    <version>1.0.0</version>
</dependency>
```

Gradle (Kotlin DSL) :

```kotlin
repositories {
    mavenCentral()
    maven { url = uri("https://jitpack.io") }
}

dependencies {
    implementation("com.github.l3miage-mallerod:markethub_contract:1.0.0")
}
```

Prérequis : Java 17 ou plus, Kotlin 2.2 ou plus.

## Contenu

| Élément | Rôle |
| --- | --- |
| `SharedApi` | Chemins des endpoints et nom du header `X-Partner-Code` |
| `SharedProductDTO`, `SharedCategoryDTO` | Produit renvoyé par `GET /products` et `GET /product/{productId}` |
| `SharedCreateOrderRequest` | Corps de `POST /orders/create-order` |
| `SharedOrderDTO` | Commande renvoyée par `POST /orders/create-order` (un objet) et `GET /orders/{orderId}` (une liste) |
| `SharedOrderStatus` | Statuts possibles d'une commande |

## Règles du contrat

- Chaque équipe communique son URL de base (ex. `http://10.0.22.241:8080/partner`). Les chemins de `SharedApi` sont relatifs à cette URL.
- L'équipe qui appelle envoie son code dans le header `X-Partner-Code` pour les endpoints de commande.
- `productIds` : l'identifiant d'un produit est répété autant de fois que la quantité commandée.
- `status` : nom d'un `SharedOrderStatus` (`VALIDATED`, `IN_PREPARATION`, `SHIPPED`, `DELIVERED`, `CANCELLED`).
- `date` : texte au format ISO-8601, par exemple `Instant.now().toString()`.
- `finalPrice` : prix après les promotions automatiques du vendeur, égal à `price` s'il n'y en a pas.

## Codes HTTP

| Endpoint | Succès | Erreurs |
| --- | --- | --- |
| `GET /products` | `200` liste de `SharedProductDTO` | |
| `GET /product/{productId}` | `200` `SharedProductDTO` | `404` produit inconnu |
| `GET /orders/{orderId}` | `200` liste de `SharedOrderDTO` | `400` header `X-Partner-Code` absent, `404` commande inconnue ou passée par une autre équipe, `404` code partenaire inconnu |
| `POST /orders/create-order` | `201` `SharedOrderDTO` | `400` header absent ou `productIds` vide, `404` produit ou code partenaire inconnu, `409` stock insuffisant |

## Exemples

Exposer l'API (Spring Web) :

```kotlin
@RestController
@RequestMapping("/partner")
class SharedApiController(private val service: SharedApiService) {
    @GetMapping(SharedApi.PRODUCTS)
    fun getProducts(): List<SharedProductDTO> = service.getProducts()

    @PostMapping(SharedApi.CREATE_ORDER)
    @ResponseStatus(HttpStatus.CREATED)
    fun createOrder(
        @RequestHeader(SharedApi.PARTNER_CODE_HEADER) partnerCode: String,
        @RequestBody request: SharedCreateOrderRequest
    ): SharedOrderDTO = service.createOrder(partnerCode, request.productIds)
}
```

Appeler une autre équipe (`RestClient`) :

```kotlin
val client = RestClient.builder()
    .baseUrl("http://10.0.22.241:8080/partner")
    .defaultHeader(SharedApi.PARTNER_CODE_HEADER, "G17")
    .build()

val products = client.get().uri(SharedApi.PRODUCTS).retrieve().body<List<SharedProductDTO>>()
val order = client.post().uri(SharedApi.CREATE_ORDER)
    .body(SharedCreateOrderRequest(listOf(12L, 12L)))
    .retrieve()
    .body<SharedOrderDTO>()
```

## Publier une nouvelle version

1. Modifier la version dans `pom.xml`.
2. Pousser, puis créer un tag du même nom : `git tag 1.1.0` puis `git push origin 1.1.0`.
3. Ouvrir `https://jitpack.io/#l3miage-mallerod/markethub_contract` et cliquer sur « Get it » pour lancer le build.

Un changement qui casse le contrat (champ renommé ou supprimé) doit être décidé avec toutes les équipes et changer le premier chiffre de la version.
