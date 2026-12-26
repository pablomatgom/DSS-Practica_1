package dss.practicas.practica_1.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import dss.practicas.practica_1.model.Warehouse;

public interface WarehouseRepo extends JpaRepository<Warehouse, Long> {

    List<Warehouse> findAllByOrderByIdAsc();
}
