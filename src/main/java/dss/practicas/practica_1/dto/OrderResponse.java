package dss.practicas.practica_1.dto;

import java.util.List;

/** Confirmación de la compra, con los precios reales con los que se cobró. */
public record OrderResponse(String username, double total, List<Line> items) {

    public record Line(Long productId, String name, int quantity,
                       double unitPrice, double subtotal) { }
}
