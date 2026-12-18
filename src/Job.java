import java.math.BigDecimal;

public class Job {
    private final String description;
    private final String specialization;
    private final BigDecimal partsCost;
    private final BigDecimal laborCost;
    private JobStatus status = JobStatus.PENDING;

    public Job(String description, String specialization, double partsCost, double laborCost) {
        if (description == null || description.isBlank()
                || specialization == null || specialization.isBlank()
                || !Double.isFinite(partsCost) || partsCost < 0
                || !Double.isFinite(laborCost) || laborCost < 0) {
            throw new IllegalArgumentException("Некоректні дані роботи");
        }
        this.description = description;
        this.specialization = specialization;
        this.partsCost = BigDecimal.valueOf(partsCost);
        this.laborCost = BigDecimal.valueOf(laborCost);
    }

    public String getSpecialization() {
        return specialization;
    }

    public BigDecimal getCost() {
        return partsCost.add(laborCost);
    }

    public JobStatus getStatus() {
        return status;
    }

    public void complete() {
        if (status == JobStatus.COMPLETED) {
            throw new IllegalStateException("Робота вже виконана");
        }
        status = JobStatus.COMPLETED;
    }

    @Override
    public String toString() {
        return description + " | Запчастини: " + partsCost + " грн | Робота: " + laborCost + " грн | Статус: " + status;
    }
}