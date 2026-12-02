package com.example.demo.domain.port.out;

import java.util.Optional;

public interface ImagenStoragePort {
    String guardar(byte[] contenido, String tipoContenido, String extension);
    Optional<Imagen> obtener(String clave);
    void eliminar(String clave);

    record Imagen(byte[] contenido, String tipoContenido) {}
}
