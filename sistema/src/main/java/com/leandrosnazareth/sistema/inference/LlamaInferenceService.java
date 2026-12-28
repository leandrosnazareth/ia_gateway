package com.leandrosnazareth.sistema.inference;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.leandrosnazareth.sistema.collaborator.AuthenticatedEmployeeLookup;
import com.leandrosnazareth.sistema.collaborator.Employee;
import com.leandrosnazareth.sistema.inference.InferenceException.Reason;
import com.leandrosnazareth.sistema.permissions.LlamaAccessAuthorizationService;

/**
 * Serviço único de inferência do Llama local. Ordem: resolver colaborador, autorizar,
 * validar a mensagem, esperar vaga no controle de carga, chamar o gateway uma vez,
 * registrar metadados. Nunca registra o texto da mensagem nem da resposta.
 */
@Service
public class LlamaInferenceService {

	private static final Logger log = LoggerFactory.getLogger(LlamaInferenceService.class);

	private final AuthenticatedEmployeeLookup employeeLookup;
	private final LlamaAccessAuthorizationService authorizationService;
	private final GatewayClient gatewayClient;
	private final InferenceCallAuditRepository auditRepository;
	private final InferenceProperties properties;
	private final LlamaLoadControl loadControl;

	public LlamaInferenceService(AuthenticatedEmployeeLookup employeeLookup,
			LlamaAccessAuthorizationService authorizationService, GatewayClient gatewayClient,
			InferenceCallAuditRepository auditRepository, InferenceProperties properties,
			LlamaLoadControl loadControl) {
		this.employeeLookup = employeeLookup;
		this.authorizationService = authorizationService;
		this.gatewayClient = gatewayClient;
		this.auditRepository = auditRepository;
		this.properties = properties;
		this.loadControl = loadControl;
	}

	public InferenceResult send(Authentication authentication, String message) {
		String correlation = UUID.randomUUID().toString();
		long start = System.nanoTime();

		Optional<Employee> employee = employeeLookup.find(authentication);
		Long employeeId = employee.map(Employee::getId).orElse(null);
		if (employeeId == null || !authorizationService.isAllowed(employeeId)) {
			record(employeeId, "DENIED", start, 0, correlation);
			throw new InferenceException(Reason.DENIED, correlation);
		}
		if (message == null || message.isBlank() || message.length() > properties.maxMessageChars()) {
			record(employeeId, "INVALID_MESSAGE", start, 0, correlation);
			throw new InferenceException(Reason.INVALID_MESSAGE, correlation);
		}

		LlamaLoadControl.Permit permit;
		try {
			permit = loadControl.acquire(employeeId);
		}
		catch (LlamaLoadControl.BusyException ex) {
			record(employeeId, "BUSY", start, ex.getWaitedMs(), correlation);
			throw new InferenceException(Reason.BUSY, correlation);
		}

		try (permit) {
			String reply = gatewayClient.complete(message);
			record(employeeId, "SUCCESS", start, permit.waitedMs(), correlation);
			return new InferenceResult(reply, correlation);
		}
		catch (GatewayException ex) {
			Reason reason = ex.getCategory() == GatewayException.Category.TIMEOUT
				? Reason.TIMEOUT : Reason.UNAVAILABLE;
			record(employeeId, ex.getCategory().name(), start, permit.waitedMs(), correlation);
			throw new InferenceException(reason, correlation);
		}
	}

	private void record(Long employeeId, String result, long startNanos, long queueWaitMs,
			String correlation) {
		long durationMs = (System.nanoTime() - startNanos) / 1_000_000L;
		try {
			auditRepository.save(new InferenceCallAudit(employeeId,
				LlamaAccessAuthorizationService.DESTINATION, properties.modelAlias(), result,
				durationMs, queueWaitMs, correlation, OffsetDateTime.now()));
		}
		catch (RuntimeException ex) {
			log.warn("Falha ao gravar metadados da chamada {}: {}", correlation,
				ex.getClass().getSimpleName());
		}
		log.info("inferencia destino={} resultado={} duracaoMs={} esperaMs={} correlacao={}",
			LlamaAccessAuthorizationService.DESTINATION, result, durationMs, queueWaitMs, correlation);
	}
}
