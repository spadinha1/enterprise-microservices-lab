package com.enterprise.lab.order.domain;

public enum OrderStatus {
	CREATED, PENDING, CONFIRMED, CANCELLED, PAID;

	public static String getDescription(OrderStatus orderStatus) {
		return switch (orderStatus) {
		case CREATED -> "Pedido criado";
		case PENDING -> "Pedido Pendente";
		case CONFIRMED -> "Pedido Confirmado";
		case PAID -> "Pedido pago";
		case CANCELLED -> "Pedido cancelado";
		};
	}
}