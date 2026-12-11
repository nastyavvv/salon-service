package vsu.cs.dto.console.response;

public record MasterResponse(Long id, String fullName, String specialization, int experienceYears) {
    @Override
    public String toString() {
        return "#" + id + " " + fullName + " — " + specialization + ", опыт " + experienceYears + " лет";
    }
}
