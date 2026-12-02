package com.example.demo.application;

import com.example.demo.application.exception.RecursoNoEncontradoException;
import com.example.demo.domain.model.EstadoProducto;
import com.example.demo.domain.model.Producto;
import com.example.demo.domain.port.in.ProductoUseCase;
import com.example.demo.domain.port.out.ImagenStoragePort;
import com.example.demo.domain.port.out.ProductoRepositoryPort;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductoService implements ProductoUseCase {
    private final ProductoRepositoryPort productos;
    private final ImagenStoragePort imagenes;

    public ProductoService(ProductoRepositoryPort productos, ImagenStoragePort imagenes) {
        this.productos = productos;
        this.imagenes = imagenes;
    }

    @Override
    @Transactional
    public Producto crear(String nombre, String descripcion, BigDecimal precio, int stock) {
        return productos.guardar(Producto.crear(nombre, descripcion, precio, stock));
    }

    @Override
    @Transactional
    public Producto actualizar(UUID id, String nombre, String descripcion, BigDecimal precio, int stock) {
        Producto producto = obtener(id);
        producto.actualizar(nombre, descripcion, precio, stock);
        return productos.guardar(producto);
    }

    @Override
    @Transactional
    public Producto cambiarEstado(UUID id, EstadoProducto estado) {
        Producto producto = obtener(id);
        producto.cambiarEstado(estado);
        return productos.guardar(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public Producto obtener(UUID id) {
        return productos.buscarPorId(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el producto " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Producto> listar() {
        return productos.listar();
    }

    @Override
    @Transactional
    public void eliminar(UUID id) {
        Producto producto = obtener(id);
        productos.eliminar(id);
        if (producto.getImagen() != null) {
            imagenes.eliminar(producto.getImagen());
        }
    }

    @Override
    @Transactional
    public Producto guardarImagen(UUID id, byte[] contenido, String tipoContenido, String extension) {
        Producto producto = obtener(id);
        String imagenAnterior = producto.getImagen();
        String nuevaImagen = imagenes.guardar(contenido, tipoContenido, extension);
        producto.cambiarImagen(nuevaImagen);
        Producto guardado = productos.guardar(producto);
        if (imagenAnterior != null) {
            imagenes.eliminar(imagenAnterior);
        }
        return guardado;
    }

    @Override
    @Transactional(readOnly = true)
    public ImagenStoragePort.Imagen obtenerImagen(UUID id) {
        Producto producto = obtener(id);
        if (producto.getImagen() == null) {
            throw new RecursoNoEncontradoException("El producto no tiene una imagen asociada");
        }
        return imagenes.obtener(producto.getImagen())
                .orElseThrow(() -> new RecursoNoEncontradoException("No se encontró la imagen del producto"));
    }

    @Override
    @Transactional
    public void eliminarImagen(UUID id) {
        Producto producto = obtener(id);
        if (producto.getImagen() == null) {
            throw new RecursoNoEncontradoException("El producto no tiene una imagen asociada");
        }
        String imagen = producto.getImagen();
        producto.cambiarImagen(null);
        productos.guardar(producto);
        imagenes.eliminar(imagen);
    }
}
