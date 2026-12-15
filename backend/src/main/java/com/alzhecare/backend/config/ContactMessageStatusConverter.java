package com.alzhecare.backend.config;

import com.alzhecare.backend.model.ContactMessageStatus;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter
public class ContactMessageStatusConverter
        implements AttributeConverter<ContactMessageStatus, String> {

    @Override
    public String convertToDatabaseColumn(ContactMessageStatus status) {
        if (status == null) {
            return null;
        }

        return switch (status) {
            case PENDIENTE -> "pendiente";
            case EN_REVISION -> "en_revision";
            case RESPONDIDO -> "respondido";
        };
    }

    @Override
    public ContactMessageStatus convertToEntityAttribute(String value) {
        if (value == null) {
            return null;
        }

        return switch (value) {
            case "pendiente" -> ContactMessageStatus.PENDIENTE;
            case "en_revision" -> ContactMessageStatus.EN_REVISION;
            case "respondido" -> ContactMessageStatus.RESPONDIDO;
            default -> throw new IllegalArgumentException(
                    "Estado de mensaje no reconocido: " + value);
        };
    }
}