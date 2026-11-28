package com.enterprise.lab.inventory.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.enterprise.lab.inventory.domain.Product;
import com.enterprise.lab.inventory.dto.ProductRequest;
import com.enterprise.lab.inventory.dto.ProductResponse;
import com.enterprise.lab.inventory.exception.DuplicateProductException;
import com.enterprise.lab.inventory.exception.InsufficientStockException;
import com.enterprise.lab.inventory.messaging.OrderItemEvent;
import com.enterprise.lab.inventory.repository.ProductRepository;

@Service
public class ProductService {

	private final ProductRepository productRepository;

	public ProductService(ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@Transactional
	public ProductResponse create(ProductRequest request) {

		if (productRepository.findBySku(request.sku()).isPresent()) {
			throw new DuplicateProductException(request.sku());
		}

		Product product = new Product();

		product.setSku(request.sku());
		product.setName(request.name());
		product.setAvailableQuantity(request.availableQuantity());
		product.setUnitPrice(request.unitPrice());

		Product saved = productRepository.save(product);

		return toResponse(saved);
	}

	@Transactional(readOnly = true)
	public Page<ProductResponse> findAll(Pageable pageable) {
		return productRepository.findAll(pageable).map(this::toResponse);
	}

	@Transactional(readOnly = true)
	public ProductResponse findById(Long id) {

		Product product = productRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Product not found: " + id));

		return toResponse(product);
	}

	private ProductResponse toResponse(Product product) {

		return new ProductResponse(product.getId(), product.getSku(), product.getName(), product.getAvailableQuantity(),
				product.getUnitPrice(), product.getVersion());
	}

	@Transactional
	public void reserveStock(List<OrderItemEvent> items) {
		for (OrderItemEvent orderItemEvent : items) {

			Product product = productRepository.findById(orderItemEvent.productId()).orElseThrow();

			if (product.getAvailableQuantity() < orderItemEvent.quantity()) {
				throw new InsufficientStockException(product.getSku());
			}

			product.setAvailableQuantity(product.getAvailableQuantity() - orderItemEvent.quantity());
		}
	}

	public List<ProductResponse> findByIds(List<Long> ids) {
		return productRepository.findAllByIdIn(ids).stream().map(this::toResponse).toList();
	}
}