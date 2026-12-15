package com.alzhecare.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ArticleRequest(

        @NotBlank(message = "El título es obligatorio") 
        @Size(max = 200, message = "El título no puede superar los 200 caracteres") 
        String titulo,

        @NotBlank(message = "El contenido es obligatorio") 
        String contenido,

        @Size(max = 255, message = "La ruta de la imagen no puede superar los 255 caracteres") 
        String imagen,

        @Size(max = 255, message = "La fuente no puede superar los 255 caracteres") 
        String fuente

) {
}