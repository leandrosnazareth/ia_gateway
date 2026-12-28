package com.leandrosnazareth.sistema.credits;

import java.time.Clock;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(CreditProperties.class)
class CreditConfig {

	/** Relógio do mês de cobrança. Os testes podem trocá-lo. */
	@Bean
	@ConditionalOnMissingBean
	Clock creditClock() {
		return Clock.systemDefaultZone();
	}
}
