package com.leandrosnazareth.sistema.inference;

/**
 * Falha ao falar com o gateway. Guarda só a categoria: nunca o corpo da resposta,
 * porque ele pode conter trechos da mensagem.
 */
public class GatewayException extends RuntimeException {

	public enum Category { UNAVAILABLE, TIMEOUT, REJECTED, INVALID_RESPONSE }

	private final Category category;

	public GatewayException(Category category) {
		super(category.name(), null, false, false);
		this.category = category;
	}

	public Category getCategory() {
		return category;
	}
}
