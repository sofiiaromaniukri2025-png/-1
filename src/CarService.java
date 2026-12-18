import java.util.HashMap;
import java.util.Map;

public class CarService {
    private final Map<String, Client> clients = new HashMap<>();
    private final Map<String, Car> cars = new HashMap<>();
    private final Map<String, Order> orders = new HashMap<>();

    public void registerClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Клієнт не може бути null");
        }
        if (clients.putIfAbsent(client.getPhone(), client) != null) {
            throw new IllegalArgumentException("Клієнт уже зареєстрований");
        }
    }

    public void registerCar(Car car) {
        if (car == null) {
            throw new IllegalArgumentException("Автомобіль не може бути null");
        }
        Client owner = clients.get(car.getOwner().getPhone());
        if (owner != car.getOwner()) {
            throw new IllegalArgumentException("Спочатку зареєструйте власника автомобіля");
        }
        if (cars.putIfAbsent(car.getVin(), car) != null) {
            throw new IllegalArgumentException("Автомобіль уже зареєстрований");
        }
    }

    public Order createOrder(String id, String phone, String vin) {
        Client client = clients.get(phone);
        Car car = cars.get(vin);

        if (client == null || car == null || car.getOwner() != client) {
            throw new IllegalArgumentException("Клієнта або автомобіль не знайдено");
        }
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Некоректний номер замовлення");
        }
        if (orders.containsKey(id)) {
            throw new IllegalArgumentException("Таке замовлення вже існує");
        }

        Order order = new Order(id, client, car);
        orders.put(id, order);
        return order;
    }
}