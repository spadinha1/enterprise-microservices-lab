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
        url("/api/orders/18")
    }

    response {
        status OK()

        headers {
            contentType(applicationJson())
        }

        body([
            status: "CREATED"
        ])
    }
}
