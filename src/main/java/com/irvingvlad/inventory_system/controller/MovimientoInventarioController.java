package com.irvingvlad.inventory_system.controller;

import com.irvingvlad.inventory_system.dto.MovimientoRequest;
import com.irvingvlad.inventory_system.dto.MovimientoResponse;
import com.irvingvlad.inventory_system.model.MovimientoInventario;
import com.irvingvlad.inventory_system.service.MovimientoInventarioService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/productos/{productoId}/movimientos")
public class MovimientoInventarioController {

    private final MovimientoInventarioService movimientoService;

    @Autowired
    public MovimientoInventarioController(MovimientoInventarioService movimientoService) {
        this.movimientoService = movimientoService;
    }

    @PostMapping
    public ResponseEntity<MovimientoResponse> registrar(@PathVariable Long productoId,
                                                        @Valid @RequestBody MovimientoRequest request,
                                                        Authentication authentication) {
        MovimientoInventario movimiento = movimientoService.registrar(
                productoId, request.tipo(), request.cantidad(), request.motivo(), authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(MovimientoResponse.from(movimiento));
    }

    @GetMapping
    public ResponseEntity<List<MovimientoResponse>> listar(@PathVariable Long productoId) {
        List<MovimientoResponse> respuesta = movimientoService.listarPorProducto(productoId).stream()
                .map(MovimientoResponse::from)
                .toList();
        return ResponseEntity.ok(respuesta);
    }
}
