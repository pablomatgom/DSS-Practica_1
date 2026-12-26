package dss.practicas.practica_1.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dss.practicas.practica_1.model.Warehouse;
import dss.practicas.practica_1.repository.WarehouseRepo;

/**
 * Almacenes de la tienda para el mapa de la app Android (práctica 3).
 * Es de solo lectura y público, como el listado de productos.
 */
@RestController
@RequestMapping("/api/warehouses")
public class WarehouseApiController {

    private final WarehouseRepo warehouseRepo;

    public WarehouseApiController(WarehouseRepo warehouseRepo) {
        this.warehouseRepo = warehouseRepo;
    }

    @GetMapping
    public List<Warehouse> list() {
        return warehouseRepo.findAllByOrderByIdAsc();
    }
}
