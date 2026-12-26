package dss.practicas.practica_1.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import dss.practicas.practica_1.model.Product;
import dss.practicas.practica_1.service.ProductService;

/**
 * API REST del catálogo para la app Android (práctica 3).
 * Los permisos están en SecurityConfig: GET es público, POST requiere
 * ADMIN o MANAGER y DELETE solo ADMIN (igual que en la parte web).
 */
@RestController
@RequestMapping("/api/products")
public class ProductApiController {

    private final ProductService productService;

    public ProductApiController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> list() {
        return productService.searchProducts(null, null, null, false);
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable Long id) {
        return productService.getProductById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    @PostMapping
    public ResponseEntity<Product> create(@RequestBody Product product) {
        validate(product);
        product.setId(null); // este endpoint siempre crea uno nuevo
        Product saved = productService.saveProduct(product);
        return ResponseEntity.created(URI.create("/api/products/" + saved.getId())).body(saved);
    }

    /** Modifica nombre, precio y stock de un producto existente (ADMIN o MANAGER). */
    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product product) {
        Product existing = productService.getProductById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Producto no encontrado"));
        validate(product);
        // El id sale de la URL, no del cuerpo: no se puede modificar otro producto
        existing.setName(product.getName().trim());
        existing.setPrice(product.getPrice());
        existing.setStock(product.getStock());
        existing.setImageUrl(product.getImageUrl());
        return productService.saveProduct(existing);
    }

    /** La validación está también aquí: no nos fiamos de lo que valide la app. */
    private void validate(Product product) {
        if (product.getName() == null || product.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El nombre es obligatorio");
        }
        if (product.getPrice() < 0 || product.getStock() < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "El precio y el stock no pueden ser negativos");
        }
        // La imagen es opcional, y un texto vacío significa que no hay
        String url = product.getImageUrl() == null ? "" : product.getImageUrl().trim();
        if (url.isEmpty()) {
            product.setImageUrl(null);
        } else if (url.length() > 500
                || !(url.startsWith("http://") || url.startsWith("https://"))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La imagen debe ser una URL http o https de hasta 500 caracteres");
        } else {
            product.setImageUrl(url);
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        if (productService.getProductById(id).isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado");
        }
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }
}
