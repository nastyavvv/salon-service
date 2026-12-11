package vsu.cs.dto.console.response;

public record AppointmentItemResponse(Long id, Long appointmentId, String description,
                                      double price, int quantity, double subtotal) {
    @Override
    public String toString() {
        return "#" + id + " " + description + " x" + quantity
                + " x " + price + " = " + subtotal;
    }
}
