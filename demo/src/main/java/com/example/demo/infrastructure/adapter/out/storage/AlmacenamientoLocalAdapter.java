package com.example.demo.infrastructure.adapter.out.storage;

import com.example.demo.domain.port.out.ImagenStoragePort;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "azure.storage", name = "enabled", havingValue = "false", matchIfMissing = true)
public class AlmacenamientoLocalAdapter implements ImagenStoragePort {
    private final Path directorio;

    public AlmacenamientoLocalAdapter(@Value("${app.storage.local-directory:./uploads}") String directorio) {
        this.directorio = Path.of(directorio).toAbsolutePath().normalize();
    }

    @Override
    public String guardar(byte[] contenido, String tipoContenido, String extension) {
        String clave = UUID.randomUUID() + "." + extension;
        try {
            Files.createDirectories(directorio);
            Files.write(directorio.resolve(clave), contenido);
            Files.writeString(directorio.resolve(clave + ".type"), tipoContenido);
            return clave;
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo guardar la imagen en disco", exception);
        }
    }

    @Override
    public Optional<Imagen> obtener(String clave) {
        Path ruta = rutaSegura(clave);
        if (!Files.exists(ruta)) {
            return Optional.empty();
        }
        try {
            String tipoContenido = Files.readString(directorio.resolve(clave + ".type"));
            return Optional.of(new Imagen(Files.readAllBytes(ruta), tipoContenido));
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo leer la imagen desde disco", exception);
        }
    }

    @Override
    public void eliminar(String clave) {
        try {
            Files.deleteIfExists(rutaSegura(clave));
            Files.deleteIfExists(directorio.resolve(clave + ".type"));
        } catch (IOException exception) {
            throw new IllegalStateException("No se pudo eliminar la imagen del disco", exception);
        }
    }

    private Path rutaSegura(String clave) {
        Path ruta = directorio.resolve(clave).normalize();
        if (!ruta.getParent().equals(directorio)) {
            throw new IllegalArgumentException("Clave de imagen no válida");
        }
        return ruta;
    }
}
