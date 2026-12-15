package com.alzhecare.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(

        @NotBlank(message = "El nombre de la categoría es obligatorio") 
        @Size(max = 100, message = "El nombre no puede superar los 100 caracteres") 
        String nombre,

        String descripcion

) {
}