package vsu.cs.domain;

import java.util.Objects;

public class AppointmentItem implements Identifiable<Long> {
    private Long id;
    private Long appointmentId;
    private String description;
    private double price;
    private int quantity;

    public AppointmentItem(Long id, Long appointmentId, String description, double price, int quantity) {
        this.id = id;
        this.appointmentId = appointmentId;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
    }

    public AppointmentItem(Long appointmentId, String description, double price, int quantity) {
        this(null, appointmentId, description, price, quantity);
    }

    @Override
    public Long getId() { return id; }

    @Override
    public void setId(Long id) { this.id = id; }

    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getSubtotal() { return price * quantity; }

    @Override
    public String toString() {
        return "AppointmentItem{id=" + id + ", appointmentId=" + appointmentId
                + ", description='" + description + "', price=" + price
                + ", qty=" + quantity + "}";
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        AppointmentItem that = (AppointmentItem) object;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
