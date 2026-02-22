public class Task {
    private final int id;
    private final String name;
    private final String data;

    public Task(int id, String name, String data) {
        this.id = id;
        this.name = name;
        this.data = data;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getData() {
        return data;
    }

    @Override
    public String toString() {
        return "Task{id=" + id + ", name=" + name + ", data=" + data + "}";
    }
}