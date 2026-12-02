package com.example.demo.infrastructure.adapter.in.web.dto;

import com.example.demo.domain.model.EstadoProducto;
import jakarta.validation.constraints.NotNull;

public record CambiarEstadoRequest(@NotNull EstadoProducto estado) {}
