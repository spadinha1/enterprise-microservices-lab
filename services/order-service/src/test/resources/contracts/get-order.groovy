package contracts

//mvn clean
//mvn sh.stubborn:stubborn-contract-maven-plugin:convert
//mvn sh.stubborn:stubborn-contract-maven-plugin:generateStubs
//mvn sh.stubborn:stubborn-contract-maven-plugin:generateTests
//mvn install -DskipTests

sh.stubborn.contract.spec.Contract.make {
    description "Deve retornar um pedido pelo ID"

    request {
        method GET()
        url "/api/orders/18"
    }

    response {
        status OK()

        headers {
            contentType(applicationJson())
        }

        body([
            id: 18,
            orderNumber: "73761a70-196f-485a-ac49-9a76e449c198",
            customerId: 150,
            status: "CREATED",
            totalAmount: 99.80,
            items: [
                [
                    id: 18,
                    productId: 1,
                    sku: "PROD-001",
                    productName: "Produto de teste",
                    quantity: 2,
                    unitPrice: 49.90,
                    subtotal: 99.80
                ]
            ],
            createdAt: "2026-11-27T12:36:37.680961",
            version: 0
        ])
    }
}
