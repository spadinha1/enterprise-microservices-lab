package com.enterprise.lab.order.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

import com.enterprise.lab.order.domain.Order;
import com.enterprise.lab.order.domain.OrderItem;
import com.enterprise.lab.order.domain.OrderStatus;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@SpringBootTest
@Testcontainers
class OrderRepositoryIntegrationTest {

	private static final PostgreSQLContainer POSTGRE_SQL_CONTAINER = new PostgreSQLContainer(
			DockerImageName.parse("postgres:17"));

	@Container
	static PostgreSQLContainer postgres = POSTGRE_SQL_CONTAINER.withDatabaseName("order_test").withUsername("test")
			.withPassword("test");
	
	@PersistenceContext
	private EntityManager entityManager;

//	@Container
//	static PostgreSQLContainer postgres = new PostgreSQLContainer(DockerImageName.parse("postgres:17"))
//			.withDatabaseName("order_test").withUsername("test").withPassword("test");

	@DynamicPropertySource
	static void configureProperties(DynamicPropertyRegistry registry) {
		registry.add("spring.datasource.url", postgres::getJdbcUrl);
		registry.add("spring.datasource.username", postgres::getUsername);
		registry.add("spring.datasource.password", postgres::getPassword);
	}

//	@Test
//	void shouldStartPostgresContainer() {
//		assertThat(postgres.isRunning()).isTrue();
//	}

	@Autowired
	private OrderRepository orderRepository;

	@Test
	void shouldSaveAndFindOrder() {

		Order order = new Order(150L);

		Order savedOrder = orderRepository.saveAndFlush(order);

		assertThat(savedOrder.getId()).isNotNull();
		assertThat(savedOrder.getCustomerId()).isEqualTo(150L);
		assertThat(savedOrder.getOrderNumber()).isNotBlank();
		assertThat(savedOrder.getStatus()).isEqualTo(OrderStatus.CREATED);
		assertThat(savedOrder.getTotalAmount()).isEqualByComparingTo("0.00");
		assertThat(savedOrder.getCreatedAt()).isNotNull();

		Order foundOrder = orderRepository.findById(savedOrder.getId()).orElseThrow();

		assertThat(foundOrder.getCustomerId()).isEqualTo(150L);
		assertThat(foundOrder.getOrderNumber()).isEqualTo(savedOrder.getOrderNumber());
	}
	
	@Test
	@Transactional
	void shouldSaveOrderWithItems() {

	    Order order = new Order(150L);

	    OrderItem item1 = new OrderItem(
	            1L,
	            "PROD-001",
	            "Teclado",
	            2,
	            new BigDecimal("100.00")
	    );

	    OrderItem item2 = new OrderItem(
	            2L,
	            "PROD-002",
	            "Mouse",
	            1,
	            new BigDecimal("50.00")
	    );

	    order.addItem(item1);
	    order.addItem(item2);

	    Order savedOrder = orderRepository.saveAndFlush(order);
	    
	    entityManager.clear();

	    Order foundOrder = orderRepository.findById(savedOrder.getId())
	            .orElseThrow();

	    assertThat(foundOrder.getItems()).hasSize(2);
	    assertThat(foundOrder.getTotalAmount())
	            .isEqualByComparingTo("250.00");

	    assertThat(savedOrder.getId()).isNotNull();
	    assertThat(savedOrder.getItems()).hasSize(2);
	    assertThat(savedOrder.getTotalAmount())
	            .isEqualByComparingTo("250.00");

	    assertThat(savedOrder.getItems())
	            .allSatisfy(item -> assertThat(item.getId()).isNotNull());
	}
}