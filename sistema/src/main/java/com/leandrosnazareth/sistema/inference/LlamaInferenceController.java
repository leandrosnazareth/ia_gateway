package com.leandrosnazareth.sistema.inference;

import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class LlamaInferenceController {

	private static final Set<String> ALLOWED_FIELDS = Set.of("mensagem");

	private final LlamaInferenceService service;

	LlamaInferenceController(LlamaInferenceService service) {
		this.service = service;
	}

	/**
	 * O corpo aceita somente o campo {@code mensagem}. Qualquer outro campo (modelo, URL,
	 * parâmetros) é rejeitado: a rota e o modelo pertencem ao servidor.
	 */
	@PostMapping("/api/llama/mensagens")
	Map<String, String> send(Authentication authentication, @RequestBody Map<String, Object> body) {
		if (!ALLOWED_FIELDS.containsAll(body.keySet())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
		}
		Object message = body.get("mensagem");
		InferenceResult result = service.send(authentication,
			message instanceof String text ? text : null);
		return Map.of("resposta", result.reply(), "correlacao", result.correlation());
	}

	@ExceptionHandler(InferenceException.class)
	ResponseEntity<Map<String, String>> handle(InferenceException ex) {
		HttpStatus status = switch (ex.getReason()) {
			case DENIED -> HttpStatus.FORBIDDEN;
			case INVALID_MESSAGE -> HttpStatus.BAD_REQUEST;
			case UNAVAILABLE -> HttpStatus.SERVICE_UNAVAILABLE;
			case TIMEOUT -> HttpStatus.GATEWAY_TIMEOUT;
			case BUSY -> HttpStatus.TOO_MANY_REQUESTS;
			case CREDITS_EXHAUSTED -> HttpStatus.PAYMENT_REQUIRED;
		};
		ResponseEntity.BodyBuilder response = ResponseEntity.status(status);
		if (ex.getReason() == InferenceException.Reason.BUSY) {
			response.header("Retry-After", "5");
		}
		return response
			.body(Map.of("erro", ex.getReason().name(), "correlacao", ex.getCorrelation()));
	}
}
