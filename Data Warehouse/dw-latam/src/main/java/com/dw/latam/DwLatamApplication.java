package com.dw.latam;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Data Warehouse America Latina.
 * Dos modos de ejecucion:
 *  - Web : mvn spring-boot:run                       -> interfaz en http://localhost:8080
 *  - ETL : mvn spring-boot:run -Dspring-boot.run.arguments="--etl.enabled=true"
 */
@SpringBootApplication
public class DwLatamApplication {

    public static void main(String[] args) {
        SpringApplication.run(DwLatamApplication.class, args);
    }
}
