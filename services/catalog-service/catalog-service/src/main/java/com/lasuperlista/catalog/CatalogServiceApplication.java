package com.lasuperlista.catalog;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.github.cdimascio.dotenv.Dotenv;

@SpringBootApplication
public class CatalogServiceApplication {

	public static void main(String[] args) {
		// Busca el .env subiendo los niveles necesarios hasta la raíz
		Dotenv dotenv = Dotenv.configure()
						.directory("../../../") // Ajusta según la profundidad exacta
						.ignoreIfMissing()
						.load();

		dotenv.entries().forEach(entry -> 
				System.setProperty(entry.getKey(), entry.getValue())
		);

		SpringApplication.run(CatalogServiceApplication.class, args);
	}

}
