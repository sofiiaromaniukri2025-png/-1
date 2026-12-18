public class CarServiceDemo {

    public static void main(String[] args) {
        CarService service = new CarService();

        System.out.println("=== 1. Реєстрація ===");

        Client client = new Client("Софія", "0991234567");
        service.registerClient(client);

        Car car = new Car("Toyota", "Corolla", "VIN123", 2022, client);
        service.registerCar(car);

        System.out.println("Клієнта зареєстровано: " + client);
        System.out.println("Автомобіль зареєстровано: " + car);

        Mechanic mechanic = new Mechanic("Андрій", "GENERAL");
        ServiceBay bay = new ServiceBay(1);

        System.out.println("\n=== 2. Успішне замовлення ===");

        Order order = service.createOrder("ORD-01", client.getPhone(), car.getVin());

        Job oilChange = new Job("Заміна масла", "GENERAL", 500, 300);
        Job diagnostics = new Job("Діагностика", "GENERAL", 200, 300);

        order.addJob(oilChange);
        order.addJob(diagnostics);

        order.diagnose();
        System.out.println("Статус: " + order.getStatus());

        order.approve();
        System.out.println("Статус: " + order.getStatus());

        order.assignMechanic(mechanic);
        order.assignServiceBay(bay);
        order.start();

        System.out.println("Замовлення виконується: " + order.getStatus());

        for (Job job : order.getJobs()) {
            order.completeJob(job);
            System.out.println("Виконано: " + job);
        }

        order.complete();
        System.out.println("Замовлення завершено: " + order.getStatus());

        System.out.println("\n=== 3. Підсумкова вартість ===");
        System.out.println("Загальна сума: " + order.getTotalCost() + " грн");

        System.out.println("\n=== 4. Порожнє замовлення ===");

        Order empty = service.createOrder("ORD-02", client.getPhone(), car.getVin());
        empty.diagnose();

        test("Погодження порожнього замовлення", empty::approve);

        System.out.println("\n=== 5. Запуск без ресурсів ===");

        Order noMechanic = prepareOrder(service, client, car, "ORD-03");
        noMechanic.assignServiceBay(new ServiceBay(2));
        test("Запуск без механіка", noMechanic::start);
        noMechanic.cancel();

        Order noBay = prepareOrder(service, client, car, "ORD-04");
        Mechanic otherMechanic = new Mechanic("Олег", "GENERAL");
        noBay.assignMechanic(otherMechanic);
        test("Запуск без сервісного поста", noBay::start);
        noBay.cancel();

        System.out.println("\n=== 6. Зайняті ресурси ===");

        Order active = prepareOrder(service, client, car, "ORD-05");
        active.assignMechanic(mechanic);
        active.assignServiceBay(bay);
        active.start();

        Order another = prepareOrder(service, client, car, "ORD-06");

        test("Призначення зайнятого механіка", () -> another.assignMechanic(mechanic));
        test("Призначення зайнятого поста", () -> another.assignServiceBay(bay));

        for (Job job : active.getJobs()) {
            active.completeJob(job);
        }
        active.complete();
        System.out.println("Ресурси звільнено після завершення");

        another.cancel();

        System.out.println("\n=== 7. Зміна завершеного замовлення ===");

        test("Додавання роботи після завершення",
                () -> order.addJob(new Job("Ремонт", "GENERAL", 200, 100)));

        System.out.println("\n=== 8. Заборонений перехід ===");

        Order invalid = service.createOrder("ORD-07", client.getPhone(), car.getVin());
        test("Погодження без діагностики", invalid::approve);

        System.out.println("\n=== 9. Скасування замовлення ===");

        invalid.cancel();
        System.out.println("Статус після скасування: " + invalid.getStatus());

        test("Повторна зміна скасованого замовлення",
                () -> invalid.addJob(new Job("Ремонт", "GENERAL", 100, 100)));

        System.out.println("\n=== Усі сценарії перевірено ===");
    }

    private static Order prepareOrder(CarService service, Client client, Car car, String id) {
        Order order = service.createOrder(id, client.getPhone(), car.getVin());
        order.addJob(new Job("Ремонт", "GENERAL", 300, 200));
        order.diagnose();
        order.approve();
        return order;
    }

    private static void test(String description, Runnable action) {
        try {
            action.run();
            System.out.println(description + ": помилки не виявлено");
        } catch (RuntimeException e) {
            System.out.println(description + ": очікувана помилка — " + e.getMessage());
        }
    }
}