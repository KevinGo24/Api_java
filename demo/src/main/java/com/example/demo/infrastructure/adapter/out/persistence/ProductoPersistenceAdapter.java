package com.example.demo.infrastructure.adapter.out.persistence;

import com.example.demo.domain.model.Producto;
import com.example.demo.domain.port.out.ProductoRepositoryPort;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ProductoPersistenceAdapter implements ProductoRepositoryPort {
    private final SpringDataProductoRepository repository;

    public ProductoPersistenceAdapter(SpringDataProductoRepository repository) {
        this.repository = repository;
    }

    @Override
    public Producto guardar(Producto producto) {
        return repository.save(ProductoJpaEntity.desdeDominio(producto)).aDominio();
    }

    @Override
    public Optional<Producto> buscarPorId(UUID id) {
        return repository.findById(id).map(ProductoJpaEntity::aDominio);
    }

    @Override
    public List<Producto> listar() {
        return repository.findAll().stream().map(ProductoJpaEntity::aDominio).toList();
    }

    @Override
    public void eliminar(UUID id) {
        repository.deleteById(id);
    }
}
