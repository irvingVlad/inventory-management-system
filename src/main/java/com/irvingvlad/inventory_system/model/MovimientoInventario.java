package com.irvingvlad.inventory_system.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "movimientos_inventario",
        indexes = @Index(name = "idx_movimiento_producto_fecha", columnList = "producto_id, fecha"))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;

    @Column(nullable = false)
    private Integer cantidad; // siempre positiva; el tipo indica si suma o resta

    @Column(nullable = false)
    private Integer stockAnterior;

    @Column(nullable = false)
    private Integer stockResultante;

    @Column(nullable = false, length = 255)
    private String motivo;

    @Column(nullable = false, length = 100)
    private String registradoPor;

    @Column(nullable = false, updatable = false)
    private Instant fecha;

    @PrePersist
    protected void alCrear() {
        this.fecha = Instant.now();
    }
}
