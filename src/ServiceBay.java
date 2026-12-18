public class ServiceBay {
    private final int number;
    private boolean busy;

    public ServiceBay(int number) {
        if (number <= 0) {
            throw new IllegalArgumentException("Некоректний номер поста");
        }
        this.number = number;
    }

    public boolean isBusy() {
        return busy;
    }

    public void setBusy(boolean busy) {
        this.busy = busy;
    }

    @Override
    public String toString() {
        return "Пост №" + number;
    }
}