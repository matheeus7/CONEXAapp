package br.conexa.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Liga as rotinas agendadas, como a revogação de Conexões expiradas (RF16). */
@Configuration
@EnableScheduling
public class AgendamentoConfig {
}
