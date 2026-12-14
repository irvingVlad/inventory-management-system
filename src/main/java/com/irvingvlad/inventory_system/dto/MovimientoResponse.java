package com.irvingvlad.inventory_system.dto;

import com.irvingvlad.inventory_system.model.MovimientoInventario;
import com.irvingvlad.inventory_system.model.TipoMovimiento;

import java.time.Instant;

public record MovimientoResponse(
        Long id,
        Long productoId,
        TipoMovimiento tipo,
        Integer cantidad,
        Integer stockAnterior,
        Integer stockResultante,
        String motivo,
        String registradoPor,
        Instant fecha
) {
    public static MovimientoResponse from(MovimientoInventario m) {
        return new MovimientoResponse(
                m.getId(),
                m.getProducto().getId(),
                m.getTipo(),
                m.getCantidad(),
                m.getStockAnterior(),
                m.getStockResultante(),
                m.getMotivo(),
                m.getRegistradoPor(),
                m.getFecha());
    }
}
