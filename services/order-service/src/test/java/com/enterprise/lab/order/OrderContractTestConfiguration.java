
package com.enterprise.lab.order;

import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.MockMvcBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;

@TestConfiguration
public class OrderContractTestConfiguration {

	@Bean
	MockMvcBuilderCustomizer jwtCustomizer(@Value("${app.security.jwt.secret}") String secret) throws Exception {

		byte[] key = Base64.getDecoder().decode(secret);

		Instant now = Instant.now();

		JWTClaimsSet claims = new JWTClaimsSet.Builder().subject("contract-test").issueTime(Date.from(now))
				.expirationTime(Date.from(now.plusSeconds(3600))).claim("roles", List.of("ROLE_USER")).build();

		SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);

		jwt.sign(new MACSigner(key));

		String token = jwt.serialize();

		return builder -> builder
				.defaultRequest(MockMvcRequestBuilders.get("/").header(HttpHeaders.AUTHORIZATION, "Bearer " + token));
	}
}
