package models.constructorForm;

public class FormResult<T> {
    private final int id;
    private final T model;

    public FormResult(int id, T model) {
        this.id = id;
        this.model = model;
    }

    public int getId() {
        return id;
    }

    public T getModel() {
        return model;
    }
}

