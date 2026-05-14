package br.com.fiap.adjtc4.dto;

public record PubSubMessage(
        String description,
        String urgency,
        String createdAt
) {}