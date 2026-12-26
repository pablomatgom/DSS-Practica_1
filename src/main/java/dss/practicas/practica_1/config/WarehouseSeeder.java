package dss.practicas.practica_1.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dss.practicas.practica_1.model.Warehouse;
import dss.practicas.practica_1.repository.WarehouseRepo;

/** Carga los almacenes de ejemplo la primera vez, cuando la tabla está vacía. */
@Configuration
public class WarehouseSeeder {

    @Bean
    public CommandLineRunner seedWarehouses(WarehouseRepo repo) {
        return args -> {
            if (repo.count() == 0) {
                repo.saveAll(List.of(
                        new Warehouse("Almacén Centro", "Granada", 37.1773, -3.5986),
                        new Warehouse("Almacén Juncaril", "Peligros", 37.2330, -3.6480),
                        new Warehouse("Almacén Armilla", "Armilla", 37.1417, -3.6190)));
            }
        };
    }
}
