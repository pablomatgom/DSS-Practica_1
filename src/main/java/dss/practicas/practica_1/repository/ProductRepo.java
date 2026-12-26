package dss.practicas.practica_1.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import dss.practicas.practica_1.model.Product;

public interface ProductRepo extends JpaRepository<Product, Long> {

    List<Product> findByNameContainingIgnoreCaseOrderByIdAsc(String name);
        // SELECT id, name, price, stock
        // FROM product
        // WHERE UPPER(name) LIKE UPPER(value1) ESCAPE '\'
        // ORDER BY id ASC;
    
    List<Product> findByPriceBetweenAndStockGreaterThanEqualOrderByIdAsc(Double minPrice, Double maxPrice, int stock);
        // SELECT id, name, price, stock
        // FROM product
        // WHERE price BETWEEN value1 AND value2
        // AND stock >= value3
        // ORDER BY id ASC;

    List<Product> findAllByOrderByIdAsc();

    // Lee el producto bloqueando su fila hasta el final de la transacción
    // (SELECT ... FOR UPDATE). Evita que dos compras simultáneas lean el mismo
    // stock y vendan la misma unidad dos veces.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p where p.id = :id")
    Optional<Product> findByIdForUpdate(@Param("id") Long id);

}
