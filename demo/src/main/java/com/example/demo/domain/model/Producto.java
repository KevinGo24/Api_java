package com.example.demo.domain.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public final class Producto {
    private final UUID id;
    private String nombre;
    private String descripcion;
    private BigDecimal precio;
    private int stock;
    private String imagen;
    private EstadoProducto estado;
    private final Instant fechaCreacion;
    private Instant fechaActualizacion;

    private Producto(
            UUID id,
            String nombre,
            String descripcion,
            BigDecimal precio,
            int stock,
            String imagen,
            EstadoProducto estado,
            Instant fechaCreacion,
            Instant fechaActualizacion) {
        validarNombre(nombre);
        validarPrecio(precio);
        validarStock(stock);
        if (id == null || estado == null || fechaCreacion == null || fechaActualizacion == null) {
            throw new IllegalArgumentException("Los datos de identificación, estado y fechas son obligatorios");
        }
        this.id = id;
        this.nombre = nombre.trim();
        this.descripcion = descripcion == null ? null : descripcion.trim();
        this.precio = precio;
        this.stock = stock;
        this.imagen = normalizarImagen(imagen);
        this.estado = estado;
        this.fechaCreacion = fechaCreacion;
        this.fechaActualizacion = fechaActualizacion;
    }

    public static Producto crear(String nombre, String descripcion, BigDecimal precio, int stock) {
        Instant ahora = Instant.now();
        return new Producto(UUID.randomUUID(), nombre, descripcion, precio, stock, null,
                EstadoProducto.ACTIVO, ahora, ahora);
    }

    public static Producto reconstituir(
            UUID id, String nombre, String descripcion, BigDecimal precio, int stock, String imagen,
            EstadoProducto estado, Instant fechaCreacion, Instant fechaActualizacion) {
        return new Producto(id, nombre, descripcion, precio, stock, imagen, estado, fechaCreacion, fechaActualizacion);
    }

    public void actualizar(String nombre, String descripcion, BigDecimal precio, int stock) {
        validarNombre(nombre);
        validarPrecio(precio);
        validarStock(stock);
        this.nombre = nombre.trim();
        this.descripcion = descripcion == null ? null : descripcion.trim();
        this.precio = precio;
        this.stock = stock;
        this.fechaActualizacion = Instant.now();
    }

    public void cambiarImagen(String imagen) {
        this.imagen = normalizarImagen(imagen);
        this.fechaActualizacion = Instant.now();
    }

    public void cambiarEstado(EstadoProducto estado) {
        if (estado == null) {
            throw new IllegalArgumentException("El estado del producto es obligatorio");
        }
        this.estado = estado;
        this.fechaActualizacion = Instant.now();
    }

    private static void validarNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio");
        }
        if (nombre.trim().length() > 150) {
            throw new IllegalArgumentException("El nombre no puede superar 150 caracteres");
        }
    }

    private static void validarPrecio(BigDecimal precio) {
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero");
        }
    }

    private static void validarStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo");
        }
    }

    private static String normalizarImagen(String imagen) {
        return imagen == null || imagen.isBlank() ? null : imagen.trim();
    }

    public UUID getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public int getStock() { return stock; }
    public String getImagen() { return imagen; }
    public EstadoProducto getEstado() { return estado; }
    public Instant getFechaCreacion() { return fechaCreacion; }
    public Instant getFechaActualizacion() { return fechaActualizacion; }
}
