package com.example.demo.infrastructure.adapter.in.web.dto;

import com.example.demo.domain.model.EstadoProducto;
import com.example.demo.domain.model.Producto;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record ProductoResponse(
        UUID id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        int stock,
        String imagenUrl,
        EstadoProducto estado,
        Instant fechaCreacion,
        Instant fechaActualizacion) {
    public static ProductoResponse desde(Producto producto) {
        String imagenUrl = producto.getImagen() == null
                ? null
                : "/api/productos/" + producto.getId() + "/imagen";
        return new ProductoResponse(
                producto.getId(), producto.getNombre(), producto.getDescripcion(), producto.getPrecio(),
                producto.getStock(), imagenUrl, producto.getEstado(),
                producto.getFechaCreacion(), producto.getFechaActualizacion());
    }
}
