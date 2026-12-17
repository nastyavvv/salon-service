package vsu.cs.dto.console.request;

import vsu.cs.domain.AppointmentStatus;

public record ChangeStatusRequest(Long appointmentId, AppointmentStatus newStatus) {}
