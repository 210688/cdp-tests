package pages.cdp;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.TasksList;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThanOrEqual;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class TaskPage {

    ElementsCollection listTask = $$("#skeleton_content");
    SelenideElement myTask = $("#my-task-showcase");

    @Step("Проверить загрузку страницы Мои задачи")
    public TaskPage checkListTasks() {
        $$("#my-task-showcase tbody tr").shouldHave(sizeGreaterThanOrEqual(1));
        return this;
    }

    @Step("Найти задачи \"{tasksName}\" ")
    public TaskPage searchTasks(TasksList tasksName) {
        $(By.name("search")).setValue(tasksName.value()).pressEnter();
        return this;
    }

    @Step("Проверить результат поиска задач, в результатах отображаются задача, \"{tasksName}\" ")
    public void checkSearchTask(TasksList tasksName) {
        myTask.shouldHave(text(tasksName.value()));
    }
}
