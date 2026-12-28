package com.leandrosnazareth.sistema.inference;

/** Falha de uma tentativa de inferência. Carrega só o motivo e a correlação. */
public class InferenceException extends RuntimeException {

	public enum Reason { DENIED, INVALID_MESSAGE, UNAVAILABLE, TIMEOUT, BUSY, CREDITS_EXHAUSTED }

	private final Reason reason;
	private final String correlation;

	public InferenceException(Reason reason, String correlation) {
		super(reason.name(), null, false, false);
		this.reason = reason;
		this.correlation = correlation;
	}

	public Reason getReason() {
		return reason;
	}

	public String getCorrelation() {
		return correlation;
	}
}
