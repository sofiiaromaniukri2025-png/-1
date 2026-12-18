public class Mechanic {
    private final String name;
    private final String specialization;
    private boolean busy;

    public Mechanic(String name, String specialization) {
        if (name == null || name.isBlank() || specialization == null || specialization.isBlank()) {
            throw new IllegalArgumentException("Некоректні дані механіка");
        }
        this.name = name;
        this.specialization = specialization;
    }

    public boolean isBusy() {
        return busy;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setBusy(boolean busy) {
        this.busy = busy;
    }

    @Override
    public String toString() {
        return name + " (" + specialization + ")";
    }
}