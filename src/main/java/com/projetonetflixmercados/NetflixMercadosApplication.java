package com.projetonetflixmercados;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Classe principal da aplicação Netflix Mercados.
 * 
 * API RESTful robusta de catálogo de mercados com geolocalização.
 * 
 * @version 1.0.0
 * @since 27 de janeiro de 2026
 */
@SpringBootApplication
@EnableJpaAuditing
public class NetflixMercadosApplication {

	public static void main(String[] args) {
		SpringApplication.run(NetflixMercadosApplication.class, args);
	}

}
