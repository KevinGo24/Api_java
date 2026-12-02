package com.example.demo.infrastructure.adapter.out.persistence;

import com.example.demo.domain.model.EstadoProducto;
import com.example.demo.domain.model.Producto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "productos")
public class ProductoJpaEntity {
    @Id
    private UUID id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 2000)
    private String descripcion;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private int stock;

    @Column(name = "imagen_clave", length = 300)
    private String imagen;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoProducto estado;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private Instant fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private Instant fechaActualizacion;

    protected ProductoJpaEntity() {}

    static ProductoJpaEntity desdeDominio(Producto producto) {
        ProductoJpaEntity entity = new ProductoJpaEntity();
        entity.id = producto.getId();
        entity.nombre = producto.getNombre();
        entity.descripcion = producto.getDescripcion();
        entity.precio = producto.getPrecio();
        entity.stock = producto.getStock();
        entity.imagen = producto.getImagen();
        entity.estado = producto.getEstado();
        entity.fechaCreacion = producto.getFechaCreacion();
        entity.fechaActualizacion = producto.getFechaActualizacion();
        return entity;
    }

    Producto aDominio() {
        return Producto.reconstituir(id, nombre, descripcion, precio, stock, imagen, estado,
                fechaCreacion, fechaActualizacion);
    }
}
