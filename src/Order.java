
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Order {
    private final String id;
    private final Client client;
    private final Car car;
    private final List<Job> jobs = new ArrayList<>();
    private OrderStatus status = OrderStatus.CREATED;
    private Mechanic mechanic;
    private ServiceBay bay;

    public Order(String id, Client client, Car car) {
        if (id == null || id.isBlank() || client == null || car == null || car.getOwner() != client)
            throw new IllegalArgumentException("Некоректне замовлення");
        this.id = id;
        this.client = client;
        this.car = car;
    }

    public void addJob(Job j) {
        check(OrderStatus.CREATED);
        if (j == null) throw new IllegalArgumentException("Робота null");
        jobs.add(j);
    }

    public void diagnose() {
        check(OrderStatus.CREATED);
        status = OrderStatus.DIAGNOSED;
    }

    public void approve() {
        check(OrderStatus.DIAGNOSED);
        if (jobs.isEmpty()) throw new IllegalStateException("Замовлення порожнє");
        status = OrderStatus.APPROVED;
    }

    public void assignMechanic(Mechanic m) {
        check(OrderStatus.APPROVED);
        if (m == null || m.isBusy()) throw new IllegalStateException("Механік зайнятий");
        for (Job j : jobs)
            if (!j.getSpecialization().equalsIgnoreCase(m.getSpecialization()))
                throw new IllegalArgumentException("Невідповідна спеціалізація");
        mechanic = m;
        m.setBusy(true);
    }

    public void assignServiceBay(ServiceBay b) {
        check(OrderStatus.APPROVED);
        if (b == null || b.isBusy()) throw new IllegalStateException("Пост зайнятий");
        bay = b;
        b.setBusy(true);
    }

    public void start() {
        check(OrderStatus.APPROVED);
        if (jobs.isEmpty() || mechanic == null || bay == null)
            throw new IllegalStateException("Не вистачає ресурсів");
        status = OrderStatus.IN_PROGRESS;
    }

    public void completeJob(Job j) {
        check(OrderStatus.IN_PROGRESS);
        if (j == null || !jobs.contains(j)) throw new IllegalArgumentException("Роботу не знайдено");
        j.complete();
    }

    public void complete() {
        check(OrderStatus.IN_PROGRESS);
        for (Job j : jobs)
            if (j.getStatus() != JobStatus.COMPLETED) throw new IllegalStateException("Є незавершені роботи");
        status = OrderStatus.COMPLETED;
        release();
    }

    public void cancel() {
        if (status != OrderStatus.CREATED && status != OrderStatus.DIAGNOSED && status != OrderStatus.APPROVED)
            throw new IllegalStateException("Скасування неможливе");
        status = OrderStatus.CANCELLED;
        release();
    }

    private void release() {
        if (mechanic != null) mechanic.setBusy(false);
        if (bay != null) bay.setBusy(false);
        mechanic = null;
        bay = null;
    }

    private void check(OrderStatus s) {
        if (status != s) throw new IllegalStateException("Очікується " + s + ", зараз " + status);
    }

    public BigDecimal getTotalCost() {
        return jobs.stream().map(Job::getCost).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<Job> getJobs() {
        return List.copyOf(jobs);
    }

    @Override
    public String toString() {
        return id + " | " + client.getName() + " | " + car + " | " + status + " | " + getTotalCost() + " грн";
    }
}
