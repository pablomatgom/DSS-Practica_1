package dss.practicas.practica_1.service;

import java.nio.charset.StandardCharsets;

import org.springframework.stereotype.Service;

import dss.practicas.practica_1.model.Product;
import dss.practicas.practica_1.repository.ProductRepo;

@Service 
public class DatabaseExportService {

    private final ProductRepo productRepo;

    public DatabaseExportService(ProductRepo productRepo) {
        this.productRepo = productRepo;
    }

    public byte[] exportDatabaseToSql() {
        StringBuilder sql = new StringBuilder();
        
        for (Product product : productRepo.findAll()) {
            
            String name = product.getName() == null
                ? "NULL"
                : "'" + product.getName().replace("'", "''") + "'";

            // La imagen es opcional, y sin ella se exporta NULL
            String imageUrl = product.getImageUrl() == null || product.getImageUrl().isBlank()
                ? "NULL"
                : "'" + product.getImageUrl().replace("'", "''") + "'";

            sql.append("INSERT INTO product (id, name, price, stock, image_url) VALUES (")
                .append(product.getId()).append(", ")
                .append(name).append(", ")
                .append(product.getPrice()).append(", ")
                .append(product.getStock()).append(", ")
                .append(imageUrl)
                .append(");\n");
    }

    return sql.toString().getBytes(StandardCharsets.UTF_8);
    }
}
