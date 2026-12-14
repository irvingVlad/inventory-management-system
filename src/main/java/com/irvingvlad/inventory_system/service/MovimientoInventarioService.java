package com.irvingvlad.inventory_system.service;

import com.irvingvlad.inventory_system.exception.RecursoNoEncontradoException;
import com.irvingvlad.inventory_system.model.MovimientoInventario;
import com.irvingvlad.inventory_system.model.Producto;
import com.irvingvlad.inventory_system.model.TipoMovimiento;
import com.irvingvlad.inventory_system.repository.MovimientoInventarioRepository;
import com.irvingvlad.inventory_system.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MovimientoInventarioService {

    private final MovimientoInventarioRepository movimientoRepository;
    private final ProductoRepository productoRepository;

    @Autowired
    public MovimientoInventarioService(MovimientoInventarioRepository movimientoRepository,
                                       ProductoRepository productoRepository) {
        this.movimientoRepository = movimientoRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional
    public MovimientoInventario registrar(Long productoId, TipoMovimiento tipo, int cantidad,
                                          String motivo, String usuario) {
        Producto producto = productoRepository.findByIdForUpdate(productoId)
                .orElseThrow(() -> new RecursoNoEncontradoException(
                        "Producto no encontrado con id: " + productoId));

        int stockAnterior = producto.getCantidadStock();
        int stockResultante = (tipo == TipoMovimiento.ENTRADA)
                ? stockAnterior + cantidad
                : stockAnterior - cantidad;

        if (stockResultante < 0) {
            throw new IllegalArgumentException(
                    "No hay suficiente stock. Stock actual: " + stockAnterior
                            + ", se intentó descontar: " + cantidad);
        }

        producto.setCantidadStock(stockResultante);
        productoRepository.save(producto);

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setProducto(producto);
        movimiento.setTipo(tipo);
        movimiento.setCantidad(cantidad);
        movimiento.setStockAnterior(stockAnterior);
        movimiento.setStockResultante(stockResultante);
        movimiento.setMotivo(motivo);
        movimiento.setRegistradoPor(usuario);

        return movimientoRepository.save(movimiento);
    }

    @Transactional(readOnly = true)
    public List<MovimientoInventario> listarPorProducto(Long productoId) {
        if (!productoRepository.existsById(productoId)) {
            throw new RecursoNoEncontradoException("Producto no encontrado con id: " + productoId);
        }
        return movimientoRepository.findByProductoIdOrderByFechaDesc(productoId);
    }
}
