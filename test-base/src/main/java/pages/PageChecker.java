package pages;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.$;

public class PageChecker {
    private final Map<Integer, Supplier<Boolean>> pageCheckers;

    public PageChecker() {
        pageCheckers = new HashMap<>();
        // Добавление методов проверки для каждой страницы
        pageCheckers.put(1, this::isPageRegistryLoaded);
        pageCheckers.put(2, this::isPageDictionaryLoaded);
        //pageCheckers.put(3, this::isPage3Loaded);
    }

    private boolean isPageRegistryLoaded() {
        return $(byText("Реестры")).exists();
    }

    private boolean isPageDictionaryLoaded() {
        return $(byText("Справочники")).exists();
    }

    public void checkPageLoaded(int pageIndex) {
        Supplier<Boolean> pageChecker = pageCheckers.get(pageIndex);
        if (pageChecker == null || !pageChecker.get()) {
            throw new IllegalStateException("Страница не загрузилась");
        }
    }
}

