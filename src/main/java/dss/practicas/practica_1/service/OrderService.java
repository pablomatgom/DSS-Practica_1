package dss.practicas.practica_1.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import dss.practicas.practica_1.dto.OrderRequest;
import dss.practicas.practica_1.dto.OrderResponse;
import dss.practicas.practica_1.model.Product;
import dss.practicas.practica_1.repository.ProductRepo;

@Service
public class OrderService {

    private final ProductRepo productRepo;

    public OrderService(ProductRepo productRepo) {
        this.productRepo = productRepo;
    }

    /**
     * Procesa una compra: valida todas las líneas y, solo si todas son posibles,
     * descuenta el stock. Es todo o nada: cualquier excepción deshace la transacción.
     */
    @Transactional
    public OrderResponse checkout(String username, List<OrderRequest.Line> lines) {
        if (lines == null || lines.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El pedido no tiene productos");
        }

        // Unimos líneas repetidas del mismo producto. TreeMap las ordena por id:
        // bloqueamos siempre en el mismo orden para evitar interbloqueos entre compras.
        Map<Long, Integer> wanted = new TreeMap<>();
        for (OrderRequest.Line line : lines) {
            if (line == null || line.productId() == null || line.quantity() < 1) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Cada línea necesita un producto y una cantidad mayor que 0");
            }
            wanted.merge(line.productId(), line.quantity(), Integer::sum);
        }

        // 1) Leer y bloquear cada producto, y comprobar el stock de todos antes de tocar nada
        Map<Long, Product> products = new TreeMap<>();
        List<String> noStock = new ArrayList<>();
        for (Map.Entry<Long, Integer> entry : wanted.entrySet()) {
            Product product = productRepo.findByIdForUpdate(entry.getKey())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "El producto " + entry.getKey() + " ya no existe en el catálogo"));
            products.put(entry.getKey(), product);
            if (product.getStock() < entry.getValue()) {
                noStock.add(product.getName() + " (pedidas " + entry.getValue()
                        + ", disponibles " + product.getStock() + ")");
            }
        }
        if (!noStock.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Stock insuficiente: " + String.join("; ", noStock));
        }

        // 2) Descontar stock y calcular el total con los PRECIOS DE LA BASE DE DATOS
        List<OrderResponse.Line> result = new ArrayList<>();
        double total = 0;
        for (Map.Entry<Long, Integer> entry : wanted.entrySet()) {
            Product product = products.get(entry.getKey());
            int quantity = entry.getValue();
            product.setStock(product.getStock() - quantity);
            productRepo.save(product);

            double subtotal = round2(product.getPrice() * quantity);
            total += subtotal;
            result.add(new OrderResponse.Line(product.getId(), product.getName(),
                    quantity, product.getPrice(), subtotal));
        }
        return new OrderResponse(username, round2(total), result);
    }

    private static double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
