package com.example.demo.domain.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ProductoTest {
    @Test
    void crearProductoAplicaValoresYFechasAutomaticas() {
        Producto producto = Producto.crear("  Teclado  ", "  Mecánico ", new BigDecimal("25.50"), 4);

        assertEquals("Teclado", producto.getNombre());
        assertEquals("Mecánico", producto.getDescripcion());
        assertEquals(EstadoProducto.ACTIVO, producto.getEstado());
        assertNotNull(producto.getFechaCreacion());
        assertEquals(producto.getFechaCreacion(), producto.getFechaActualizacion());
    }

    @Test
    void rechazaNombreVacioPrecioNoPositivoYStockNegativo() {
        assertThrows(IllegalArgumentException.class,
                () -> Producto.crear("  ", null, BigDecimal.ONE, 0));
        assertThrows(IllegalArgumentException.class,
                () -> Producto.crear("Producto", null, BigDecimal.ZERO, 0));
        assertThrows(IllegalArgumentException.class,
                () -> Producto.crear("Producto", null, BigDecimal.ONE, -1));
    }

    @Test
    void actualizarModificaDatosYActualizaFecha() throws InterruptedException {
        Producto producto = Producto.crear("Producto", null, BigDecimal.ONE, 0);
        var fechaCreacion = producto.getFechaCreacion();
        Thread.sleep(2);

        producto.actualizar("Nuevo nombre", "Descripción", new BigDecimal("2.50"), 10);

        assertEquals("Nuevo nombre", producto.getNombre());
        assertEquals(fechaCreacion, producto.getFechaCreacion());
        assertTrue(producto.getFechaActualizacion().isAfter(fechaCreacion));
    }
}
