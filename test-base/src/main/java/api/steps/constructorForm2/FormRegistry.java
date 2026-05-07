package api.steps.constructorForm2;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class FormRegistry {

    private final Set<Integer> createdFormIds = ConcurrentHashMap.newKeySet();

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
