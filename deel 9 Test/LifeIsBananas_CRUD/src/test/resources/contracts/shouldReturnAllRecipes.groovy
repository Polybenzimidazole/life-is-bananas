import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "Devrait retourner la liste de toutes les recettes (GET /recipes/all)"

    request {
        method GET()
        url '/recipes/all'
    }

    response {
        status OK()
        headers {
            contentType applicationJson()
        }
        body([
                [
                        id: 1,
                        name: "Spaghetti Bolognese",
                        description: "Klassieke Italiaanse pasta met gehakt en tomatensaus."
                ],
                [
                        id: 2,
                        name: "Bananenpannenkoeken",
                        description: "Luchtige pannenkoeken van rijpe bananen en eieren."
                ]
        ])
    }
}
