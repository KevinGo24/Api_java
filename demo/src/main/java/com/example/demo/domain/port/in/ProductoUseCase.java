package com.example.demo.domain.port.in;

import com.example.demo.domain.model.EstadoProducto;
import com.example.demo.domain.model.Producto;
import com.example.demo.domain.port.out.ImagenStoragePort;
import java.util.List;
import java.util.UUID;

public interface ProductoUseCase {
    Producto crear(String nombre, String descripcion, java.math.BigDecimal precio, int stock);
    Producto actualizar(UUID id, String nombre, String descripcion, java.math.BigDecimal precio, int stock);
    Producto cambiarEstado(UUID id, EstadoProducto estado);
    Producto obtener(UUID id);
    List<Producto> listar();
    void eliminar(UUID id);
    Producto guardarImagen(UUID id, byte[] contenido, String tipoContenido, String extension);
    ImagenStoragePort.Imagen obtenerImagen(UUID id);
    void eliminarImagen(UUID id);
}
