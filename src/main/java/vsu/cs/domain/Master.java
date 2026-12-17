package vsu.cs.domain;

import java.util.Objects;

public class Master implements Identifiable<Long> {
    private Long id;
    private String fullName;
    private String specialization;
    private int experienceYears;

    public Master(Long id, String fullName, String specialization, int experienceYears) {
        this.id = id;
        this.fullName = fullName;
        this.specialization = specialization;
        this.experienceYears = experienceYears;
    }

    public Master(String fullName, String specialization, int experienceYears) {
        this(null, fullName, specialization, experienceYears);
    }

    @Override
    public Long getId() { return id; }

    @Override
    public void setId(Long id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public int getExperienceYears() { return experienceYears; }
    public void setExperienceYears(int experienceYears) { this.experienceYears = experienceYears; }

    @Override
    public String toString() {
        return "Master{id=" + id + ", fullName='" + fullName + "', specialization='"
                + specialization + "', experienceYears=" + experienceYears + "}";
    }

    @Override
    public boolean equals(Object object) {
        if (object == null || getClass() != object.getClass()) return false;
        Master master = (Master) object;
        return Objects.equals(id, master.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
