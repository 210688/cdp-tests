package api.steps.constructorForm2;

import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

public class FormRegistry {

    private final Queue<Integer> createdFormIds = new ConcurrentLinkedQueue<>();

    public void register(int formId) {
        createdFormIds.add(formId);
    }

    public List<Integer> getAll() {
        return new ArrayList<>(createdFormIds);
    }

    public void clear() {
        createdFormIds.clear();
    }

    public boolean isEmpty() {
        return createdFormIds.isEmpty();
    }
}
