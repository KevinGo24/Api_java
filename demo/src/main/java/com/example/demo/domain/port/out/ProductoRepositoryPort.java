package com.example.demo.domain.port.out;

import com.example.demo.domain.model.Producto;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductoRepositoryPort {
    Producto guardar(Producto producto);
    Optional<Producto> buscarPorId(UUID id);
    List<Producto> listar();
    void eliminar(UUID id);
}
