package dss.practicas.practica_1.dto;

import java.util.List;

/**
 * Pedido que envía la app: solo ids y cantidades. Los precios NO viajan en la
 * petición, los lee el servidor de la base de datos.
 *
 * JSON: {"items":[{"productId":1,"quantity":2}]}
 */
public record OrderRequest(List<Line> items) {

    public record Line(Long productId, int quantity) { }
}
