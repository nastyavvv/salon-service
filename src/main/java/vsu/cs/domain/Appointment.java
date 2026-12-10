package vsu.cs.domain;

import java.time.LocalDateTime;
import java.util.Objects;

public class Appointment implements Identifiable<Long> {
    private Long id;
    private Long clientId;
    private Long masterId;
    private AppointmentStatus status;
    private LocalDateTime createdAt;
    private double totalPrice;

    public Appointment(Long id, Long clientId, Long masterId, AppointmentStatus status,
                       LocalDateTime createdAt, double totalPrice) {
        this.id = id;
        this.clientId = clientId;
        this.masterId = masterId;
        this.status = status;
        this.createdAt = createdAt;
        this.totalPrice = totalPrice;
    }

    public Appointment(Long clientId, Long masterId, AppointmentStatus status,
                       LocalDateTime createdAt, double totalPrice) {
        this(null, clientId, masterId, status, createdAt, totalPrice);
    }

    @Override
    public Long getId() { return id; }

    @Override
    public void setId(Long id) { this.id = id; }

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public Long getMasterId() { return masterId; }
    public void setMasterId(Long masterId) { this.masterId = masterId; }

    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    @Override
    public String toString() {
        return "Appointment{id=" + id + ", clientId=" + clientId + ", masterId=" + masterId
                + ", status=" + status + ", createdAt=" + createdAt + ", totalPrice=" + totalPrice + "}";
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        Appointment appointment = (Appointment) object;
        return Objects.equals(id, appointment.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
