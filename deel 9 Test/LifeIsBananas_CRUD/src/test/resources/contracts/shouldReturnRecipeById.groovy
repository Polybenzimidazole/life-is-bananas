import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "Devrait retourner une recette spécifique selon son ID (GET /recipes/1)"

    request {
        method GET()
        url '/recipes/1'
    }

    response {
        status OK()
        headers {
            contentType applicationJson()
        }
        body([
                id: 1,
                name: "Spaghetti Bolognese",
                description: "Klassieke Italiaanse pasta met gehakt en tomatensaus."
        ])
    }
}
