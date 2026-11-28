package com.enterprise.lab.inventory.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.enterprise.lab.inventory.dto.ProductRequest;
import com.enterprise.lab.inventory.dto.ProductResponse;
import com.enterprise.lab.inventory.service.ProductService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductService productService;

	public ProductController(ProductService productService) {
		this.productService = productService;
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ProductResponse create(@Valid @RequestBody ProductRequest request) {
		return productService.create(request);
	}

	@GetMapping("/{id}")
	public ProductResponse findById(@PathVariable Long id) {
		return productService.findById(id);
	}

	@GetMapping
	public Page<ProductResponse> findAll(@PageableDefault(size = 10, sort = "id") Pageable pageable) {

		return productService.findAll(pageable);
	}

	@GetMapping("/by-ids")
	public List<ProductResponse> findByIds(@RequestParam List<Long> ids) {
		return productService.findByIds(ids);
	}

	@GetMapping("/test/slow")
	ResponseEntity<String> slow() throws InterruptedException {

		Thread.sleep(2000);

		return ResponseEntity.ok("Inventory respondeu!");
	}
}