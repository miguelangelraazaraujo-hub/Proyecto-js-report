package com.alzhecare.backend.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ArticleCategoryRequest(

        @NotNull(message = "El identificador del artículo es obligatorio") 
        @Positive(message = "El identificador del artículo debe ser positivo") 
        Integer idArticulo,

        @NotNull(message = "El identificador de la categoría es obligatorio")
        @Positive(message = "El identificador de la categoría debe ser positivo") 
        Integer idCategoria

) {
}