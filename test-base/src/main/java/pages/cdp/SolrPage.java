package pages.cdp;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import java.io.File;

import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.DownloadOptions.using;
import static com.codeborne.selenide.FileDownloadMode.FOLDER;
import static com.codeborne.selenide.Selenide.$;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;
import static utils.TimeoutProviderForDifferentEnvironments.longTimeout;

public class SolrPage {

    private final SelenideElement
            searchPanelBlock = $("search-admin"),
            downloadingReportBlock = $("#downloadReport-link"),
            downloadingReportButton = $(".fa-download");


    @Step("Проверить отображение \"Панели управления данными подсистемы поиска\"")
    public SolrPage checkVisibleBlockData() {
        searchPanelBlock.should(visible);
        return this;
    }

    @Step("Перейти на вкладку \"Выгрузка отчета\"")
    public SolrPage goToDownloadingReport() {
        downloadingReportBlock.click();
        return this;
    }

    public void checkDownloadReport() {
        step("Нажать на кнопку \"Выгрузить отчёт\" ", () -> {
            File exportedFile = downloadingReportButton.download(using(FOLDER)
                    .withTimeout(longTimeout()));
            step("Дождаться завершения загрузки файла", () -> {
                assertThat(exportedFile.getName()).matches(".*\\.xlsx");
            });
        });
    }
}
