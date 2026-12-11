package vsu.cs.dto.console.request;

public record AddItemRequest(Long appointmentId, String description, double price, int quantity) {}
