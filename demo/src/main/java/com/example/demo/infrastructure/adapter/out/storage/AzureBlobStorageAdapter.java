package com.example.demo.infrastructure.adapter.out.storage;

import com.azure.core.util.BinaryData;
import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.blob.models.BlobHttpHeaders;
import com.example.demo.domain.port.out.ImagenStoragePort;
import java.io.ByteArrayOutputStream;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "azure.storage", name = "enabled", havingValue = "true")
public class AzureBlobStorageAdapter implements ImagenStoragePort {
    private final BlobContainerClient contenedor;

    public AzureBlobStorageAdapter(
            @Value("${azure.storage.connection-string}") String connectionString,
            @Value("${azure.storage.container:producto-imagenes}") String nombreContenedor) {
        if (connectionString.isBlank()) {
            throw new IllegalStateException("AZURE_STORAGE_CONNECTION_STRING es obligatorio al habilitar Azure Blob");
        }
        this.contenedor = new BlobServiceClientBuilder()
                .connectionString(connectionString)
                .buildClient()
                .getBlobContainerClient(nombreContenedor);
        this.contenedor.createIfNotExists();
    }

    @Override
    public String guardar(byte[] contenido, String tipoContenido, String extension) {
        String clave = UUID.randomUUID() + "." + extension;
        BlobClient blob = contenedor.getBlobClient(clave);
        blob.upload(BinaryData.fromBytes(contenido), true);
        blob.setHttpHeaders(new BlobHttpHeaders().setContentType(tipoContenido));
        return clave;
    }

    @Override
    public Optional<Imagen> obtener(String clave) {
        BlobClient blob = contenedor.getBlobClient(clave);
        if (!blob.exists()) {
            return Optional.empty();
        }
        ByteArrayOutputStream contenido = new ByteArrayOutputStream();
        blob.downloadStream(contenido);
        String tipoContenido = blob.getProperties().getContentType();
        return Optional.of(new Imagen(contenido.toByteArray(),
                tipoContenido == null ? "application/octet-stream" : tipoContenido));
    }

    @Override
    public void eliminar(String clave) {
        contenedor.getBlobClient(clave).deleteIfExists();
    }
}
