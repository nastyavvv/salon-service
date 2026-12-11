package vsu.cs.service;

import vsu.cs.domain.Appointment;
import vsu.cs.domain.Master;
import vsu.cs.exception.EntityNotFoundException;
import vsu.cs.repository.AppointmentItemRepository;
import vsu.cs.repository.AppointmentRepository;
import vsu.cs.repository.MasterRepository;
import vsu.cs.utils.Validator;

import java.util.List;

public class MasterService {
    private final MasterRepository masterRepository;
    private final AppointmentRepository appointmentRepository;
    private final AppointmentItemRepository itemRepository;

    public MasterService(MasterRepository masterRepository,
                         AppointmentRepository appointmentRepository,
                         AppointmentItemRepository itemRepository) {
        this.masterRepository = masterRepository;
        this.appointmentRepository = appointmentRepository;
        this.itemRepository = itemRepository;
    }

    public Master createMaster(String fullName, String specialization, int experienceYears) {
        Validator.requireNotBlank(fullName, "Master full name");
        Validator.requireNotBlank(specialization, "Master specialization");
        Validator.requireExperienceInRange(experienceYears, "Experience years");

        return masterRepository.save(new Master(fullName, specialization, experienceYears));
    }

    public Master updateMaster(Long id, String fullName, String specialization, int experienceYears) {
        Master master = masterRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Master not found: " + id)
        );

        Validator.requireNotBlank(fullName, "Master full name");
        Validator.requireNotBlank(specialization, "Master specialization");
        Validator.requireExperienceInRange(experienceYears, "Experience years");

        master.setFullName(fullName);
        master.setSpecialization(specialization);
        master.setExperienceYears(experienceYears);

        return masterRepository.save(master);
    }

    public List<Master> getAllMasters() {
        return masterRepository.findAll();
    }

    public Master getMaster(Long id) {
        return masterRepository.findById(id).orElseThrow(
                () -> new EntityNotFoundException("Master not found: " + id)
        );
    }

    public void deleteMaster(Long id) {
        if (!masterRepository.existsById(id)) {
            throw new EntityNotFoundException("Master not found: " + id);
        }
        for (Appointment appointment : appointmentRepository.findByMasterId(id)) {
            itemRepository.deleteByAppointmentId(appointment.getId());
            appointmentRepository.deleteById(appointment.getId());
        }
        masterRepository.deleteById(id);
    }
}
