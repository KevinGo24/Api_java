package com.example.demo.infrastructure.adapter.out.persistence;

import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface SpringDataProductoRepository extends JpaRepository<ProductoJpaEntity, UUID> {}
