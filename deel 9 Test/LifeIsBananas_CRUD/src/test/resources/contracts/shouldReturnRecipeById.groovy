import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "should return recipe by id (GET /recipes/{id})"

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
