package com.enterprise.lab.gateway;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.equalTo;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.post;
import static com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.reactive.server.WebTestClient.bindToServer;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.github.tomakehurst.wiremock.WireMockServer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GatewayRoutingTest {

	static WireMockServer identityServer;
	static WireMockServer orderServer;
	static WireMockServer inventoryServer;

	@Test
	void shouldStartMockServers() {

		assertTrue(identityServer.isRunning());
		assertTrue(orderServer.isRunning());
		assertTrue(inventoryServer.isRunning());
	}

	@DynamicPropertySource
	static void configureGatewayRoutes(DynamicPropertyRegistry registry) {

		registry.add("gateway.identity-uri", identityServer::baseUrl);
		registry.add("gateway.order-uri", orderServer::baseUrl);
		registry.add("gateway.inventory-uri", inventoryServer::baseUrl);
	}

	@BeforeAll
	static void startMockServers() {

		identityServer = new WireMockServer(options().dynamicPort());
		orderServer = new WireMockServer(options().dynamicPort());
		inventoryServer = new WireMockServer(options().dynamicPort());

		identityServer.start();
		orderServer.start();
		inventoryServer.start();
	}

	@AfterAll
	static void stopMockServers() {

		identityServer.stop();
		orderServer.stop();
		inventoryServer.stop();
	}

	@LocalServerPort
	int gatewayPort;

	@Test
	void shouldRouteAuthRequestToIdentityService() {

		identityServer.stubFor(post(urlEqualTo("/api/auth/login"))
				.willReturn(aResponse().withStatus(200).withHeader("Content-Type", "application/json").withBody("""
						{
						    "token": "mock-token",
						    "authenticated": true
						}
						""")));

		WebTestClient client = bindToServer().baseUrl("http://localhost:" + gatewayPort).build();

		client.post().uri("/api/auth/login").header("Content-Type", "application/json")
				.header("Authorization", "Bearer mock-jwt-token").bodyValue("""
						{
						    "username": "admin",
						    "password": "lvgqdndn17"
						}
						""").exchange().expectStatus().isOk().expectBody().jsonPath("$.token").isEqualTo("mock-token")
				.jsonPath("$.authenticated").isEqualTo(true);

		identityServer.verify(postRequestedFor(urlEqualTo("/api/auth/login")));
		identityServer.verify(postRequestedFor(urlEqualTo("/api/auth/login")).withHeader("Authorization",
				equalTo("Bearer mock-jwt-token")));
	}

	@Test
	void shouldRouteOrderRequestToOrderService() {

		orderServer.stubFor(post(urlEqualTo("/api/orders"))
				.willReturn(aResponse().withStatus(201).withHeader("Content-Type", "application/json").withBody("""
						{
						    "id": 100,
						    "status": "CREATED"
						}
						""")));

		WebTestClient client = bindToServer().baseUrl("http://localhost:" + gatewayPort).build();

		client.post().uri("/api/orders").header("Content-Type", "application/json")
				.header("Authorization", "Bearer mock-jwt-token").bodyValue("""
						{
						    "customerId": 10,
						    "items": [
						        {
						            "productId": 1,
						            "quantity": 2
						        }
						    ]
						}
						""").exchange().expectStatus().isCreated().expectBody().jsonPath("$.id").isEqualTo(100)
				.jsonPath("$.status").isEqualTo("CREATED");

		orderServer.verify(postRequestedFor(urlEqualTo("/api/orders")).withHeader("Authorization",
				equalTo("Bearer mock-jwt-token")));
	}

	@Test
	void shouldRouteProductRequestToInventoryService() {

		inventoryServer.stubFor(get(urlEqualTo("/api/products"))
				.willReturn(aResponse().withStatus(200).withHeader("Content-Type", "application/json").withBody("""
						[
						    {
						        "id": 1,
						        "name": "Product Test",
						        "stock": 50
						    }
						]
						""")));

		WebTestClient client = bindToServer().baseUrl("http://localhost:" + gatewayPort).build();

		client.get().uri("/api/products").header("Authorization", "Bearer mock-jwt-token").exchange().expectStatus()
				.isOk().expectBody().jsonPath("$[0].id").isEqualTo(1).jsonPath("$[0].name").isEqualTo("Product Test")
				.jsonPath("$[0].stock").isEqualTo(50);

		inventoryServer.verify(getRequestedFor(urlEqualTo("/api/products")).withHeader("Authorization",
				equalTo("Bearer mock-jwt-token")));
	}

	@Test
	void shouldReturnNotFoundForUnknownRoute() {

		WebTestClient client = bindToServer().baseUrl("http://localhost:" + gatewayPort).build();

		client.get().uri("/rota-inexistente").exchange().expectStatus().isNotFound();
	}

	@Test
	void shouldForwardForbiddenResponse() {

		orderServer.stubFor(get(urlEqualTo("/api/orders/blocked")).willReturn(aResponse().withStatus(403)));

		WebTestClient client = bindToServer().baseUrl("http://localhost:" + gatewayPort).build();

		client.get().uri("/api/orders/blocked").exchange().expectStatus().isForbidden();
	}

	@Test
	void shouldForwardInternalServerErrorResponse() {

		inventoryServer.stubFor(get(urlEqualTo("/api/products/error")).willReturn(aResponse().withStatus(500)));

		WebTestClient client = bindToServer().baseUrl("http://localhost:" + gatewayPort).build();

		client.get().uri("/api/products/error").exchange().expectStatus().is5xxServerError();
	}

}