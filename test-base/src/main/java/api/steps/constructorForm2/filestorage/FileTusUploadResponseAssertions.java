package api.steps.constructorForm2.filestorage;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.assertj.core.api.SoftAssertions;

public class FileTusUploadResponseAssertions {

        private final Response response;
        private final SoftAssertions softly = new SoftAssertions();

        private FileTusUploadResponseAssertions(Response response) {
            this.response = response;
        }

        public static FileTusUploadResponseAssertions assertThat(Response response) {
            return new FileTusUploadResponseAssertions(response);
        }

        @Step("Проверить ошибку неполной TUS-загрузки")
        public FileTusUploadResponseAssertions incompleteUploadError() {
            softly.assertThat(response.statusCode())
                    .as("Статус неполной TUS-загрузки")
                    .isEqualTo(500);

            softly.assertThat(response.asString())
                    .as("Сообщение об ошибке неполной TUS-загрузки")
                    .contains("не загружен до конца");

            return this;
        }

        public void assertAll() {
            softly.assertAll();
        }
    }
