package vsu.cs.facade;

import vsu.cs.domain.Master;
import vsu.cs.service.MasterService;

import java.util.List;

public final class MasterFacade {
    private final MasterService masterService;

    public MasterFacade(MasterService masterService) {
        this.masterService = masterService;
    }

    public Master create(String fullName, String specialization, int experienceYears) {
        return masterService.createMaster(fullName, specialization, experienceYears);
    }

    public Master update(Long id, String fullName, String specialization, int experienceYears) {
        return masterService.updateMaster(id, fullName, specialization, experienceYears);
    }

    public List<Master> getAll() {
        return masterService.getAllMasters();
    }

    public Master get(Long id) {
        return masterService.getMaster(id);
    }

    public void delete(Long id) {
        masterService.deleteMaster(id);
    }
}
