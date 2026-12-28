package com.leandrosnazareth.sistema.credits;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Cota e tarifa do Llama local. Valores iniciais fictícios de desenvolvimento. */
@ConfigurationProperties("ia-gateway.credits")
public record CreditProperties(
		@DefaultValue("100") long localMonthlyQuota,
		@DefaultValue("1") long localCostPerSend) {

	public CreditProperties {
		if (localMonthlyQuota < 1 || localCostPerSend < 1) {
			throw new IllegalArgumentException("Cota e tarifa de créditos devem ser positivas");
		}
	}
}
