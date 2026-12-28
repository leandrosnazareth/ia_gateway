package com.leandrosnazareth.sistema.inference;

/** Fronteira com o gateway de inferência (LiteLLM). */
public interface GatewayClient {

	/** Envia a mensagem uma única vez e devolve a resposta completa. Não repete a chamada. */
	String complete(String message);

	/** Informa se o gateway e o modelo configurado respondem agora. Nunca lança exceção. */
	boolean isHealthy();
}
