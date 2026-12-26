package dss.practicas.practica_1.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dss.practicas.practica_1.dto.OrderRequest;
import dss.practicas.practica_1.dto.OrderResponse;
import dss.practicas.practica_1.service.OrderService;

/**
 * Compra desde la app Android. Requiere estar autenticado (cualquier rol):
 * sin credenciales responde 401 (regla en SecurityConfig).
 */
@RestController
@RequestMapping("/api/orders")
public class OrderApiController {

    private final OrderService orderService;

    public OrderApiController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> create(
            @RequestBody OrderRequest request, Authentication authentication) {
        OrderResponse response = orderService.checkout(authentication.getName(), request.items());
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
