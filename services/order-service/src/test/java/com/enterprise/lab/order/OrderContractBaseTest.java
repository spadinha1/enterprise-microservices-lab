
package com.enterprise.lab.order;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import io.restassured.module.mockmvc.RestAssuredMockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(OrderContractTestConfiguration.class)
public abstract class OrderContractBaseTest {

	@Autowired
	private MockMvc mockMvc;

	@Value("${app.security.jwt.secret}")
	private String jwtSecret;

	@BeforeEach
	void setup() throws Exception {
		RestAssuredMockMvc.mockMvc(mockMvc);
	}

}
