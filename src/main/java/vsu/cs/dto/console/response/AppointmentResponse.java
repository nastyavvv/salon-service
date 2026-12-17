package vsu.cs.dto.console.response;

import vsu.cs.domain.AppointmentStatus;

import java.time.LocalDateTime;

public record AppointmentResponse(Long id, Long clientId, Long masterId, AppointmentStatus status,
                                 LocalDateTime createdAt, double totalPrice) {
    @Override
    public String toString() {
        return "#" + id + " client #" + clientId + " master #" + masterId + " [" + status + "] "
                + createdAt.toLocalDate() + " total=" + totalPrice;
    }
}
