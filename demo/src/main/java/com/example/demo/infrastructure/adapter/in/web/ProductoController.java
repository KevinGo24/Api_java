package com.example.demo.infrastructure.adapter.in.web;

import com.example.demo.domain.model.EstadoProducto;
import com.example.demo.domain.model.Producto;
import com.example.demo.domain.port.in.ProductoUseCase;
import com.example.demo.domain.port.out.ImagenStoragePort;
import com.example.demo.infrastructure.adapter.in.web.dto.ActualizarProductoRequest;
import com.example.demo.infrastructure.adapter.in.web.dto.CambiarEstadoRequest;
import com.example.demo.infrastructure.adapter.in.web.dto.CrearProductoRequest;
import com.example.demo.infrastructure.adapter.in.web.dto.ProductoResponse;
import jakarta.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {
    private static final int MAX_IMAGEN_BYTES = 5 * 1024 * 1024;
    private final ProductoUseCase productos;

    public ProductoController(ProductoUseCase productos) {
        this.productos = productos;
    }

    @PostMapping
    public ResponseEntity<ProductoResponse> crear(@Valid @RequestBody CrearProductoRequest request) {
        Producto producto = productos.crear(
                request.nombre(), request.descripcion(), request.precio(), request.stock());
        var uri = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(producto.getId()).toUri();
        return ResponseEntity.created(uri).body(ProductoResponse.desde(producto));
    }

    @GetMapping
    public List<ProductoResponse> listar() {
        return productos.listar().stream().map(ProductoResponse::desde).toList();
    }

    @GetMapping("/{id}")
    public ProductoResponse obtener(@PathVariable UUID id) {
        return ProductoResponse.desde(productos.obtener(id));
    }

    @PutMapping("/{id}")
    public ProductoResponse actualizar(
            @PathVariable UUID id, @Valid @RequestBody ActualizarProductoRequest request) {
        return ProductoResponse.desde(productos.actualizar(
                id, request.nombre(), request.descripcion(), request.precio(), request.stock()));
    }

    @PutMapping("/{id}/estado")
    public ProductoResponse cambiarEstado(
            @PathVariable UUID id, @Valid @RequestBody CambiarEstadoRequest request) {
        EstadoProducto estado = request.estado();
        return ProductoResponse.desde(productos.cambiarEstado(id, estado));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable UUID id) {
        productos.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/imagen", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductoResponse cargarImagen(
            @PathVariable UUID id, @RequestPart("archivo") MultipartFile archivo) throws IOException {
        if (archivo.isEmpty()) {
            throw new IllegalArgumentException("El archivo de imagen está vacío");
        }
        if (archivo.getSize() > MAX_IMAGEN_BYTES) {
            throw new IllegalArgumentException("La imagen no puede superar 5 MB");
        }
        byte[] contenido = archivo.getBytes();
        TipoImagen tipo = detectarTipo(contenido);
        return ProductoResponse.desde(
                productos.guardarImagen(id, contenido, tipo.mimeType(), tipo.extension()));
    }

    @GetMapping("/{id}/imagen")
    public ResponseEntity<byte[]> obtenerImagen(@PathVariable UUID id) {
        ImagenStoragePort.Imagen imagen = productos.obtenerImagen(id);
        MediaType tipo = MediaType.parseMediaType(imagen.tipoContenido());
        return ResponseEntity.ok()
                .contentType(tipo)
                .cacheControl(CacheControl.noCache())
                .body(imagen.contenido());
    }

    @DeleteMapping("/{id}/imagen")
    public ResponseEntity<Void> eliminarImagen(@PathVariable UUID id) {
        productos.eliminarImagen(id);
        return ResponseEntity.noContent().build();
    }

    private static TipoImagen detectarTipo(byte[] bytes) {
        if (bytes.length >= 3
                && (bytes[0] & 0xff) == 0xff
                && (bytes[1] & 0xff) == 0xd8
                && (bytes[2] & 0xff) == 0xff) {
            return new TipoImagen("image/jpeg", "jpg");
        }
        if (bytes.length >= 8
                && (bytes[0] & 0xff) == 0x89
                && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G'
                && (bytes[4] & 0xff) == 0x0d && (bytes[5] & 0xff) == 0x0a
                && (bytes[6] & 0xff) == 0x1a && (bytes[7] & 0xff) == 0x0a) {
            return new TipoImagen("image/png", "png");
        }
        if (bytes.length >= 12
                && ascii(bytes, 0, "RIFF")
                && ascii(bytes, 8, "WEBP")) {
            return new TipoImagen("image/webp", "webp");
        }
        throw new IllegalArgumentException("Formato no permitido: solo se aceptan JPG, PNG o WebP");
    }

    private static boolean ascii(byte[] bytes, int offset, String expected) {
        for (int index = 0; index < expected.length(); index++) {
            if (bytes[offset + index] != expected.charAt(index)) {
                return false;
            }
        }
        return true;
    }

    private record TipoImagen(String mimeType, String extension) {}
}
