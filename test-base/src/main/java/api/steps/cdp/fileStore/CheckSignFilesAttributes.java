package api.steps.cdp.fileStore;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import models.cdp.filestore.sign.ExpectedCertData;
import models.cdp.filestore.sign.attributes.CertAttrsItem;
import models.cdp.filestore.sign.attributes.SignAttrResponseItem;
import models.cdp.filestore.sign.infoForSign.SignAttrResponse;

import java.io.IOException;
import java.time.OffsetDateTime;

import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static utils.SoftAssertUtils.assertAll;
import static utils.SoftAssertUtils.softAssertions;


public class CheckSignFilesAttributes {

    public static void assertSignatureCertificate(CertAttrsItem certAttrsItem,
                                                  ExpectedCertData expectedData) {

        step("Проверить данные сертификата подписи", () -> {

            softAssertions().assertThat(certAttrsItem.getCertSerialNumber())
                    .as("Серийный номер сертификата")
                    .isEqualTo(expectedData.getCertSerialNumber());

            softAssertions().assertThat(certAttrsItem.getCertThumbprint())
                    .as("Отпечаток сертификата")
                    .isEqualTo(expectedData.getCertThumbprint());

            softAssertions().assertThat(certAttrsItem.getCertSignatureAlgorithm())
                    .as("Алгоритм подписи сертификата")
                    .isEqualTo(expectedData.getCertSignatureAlgorithm());

            softAssertions().assertThat(certAttrsItem.getCertIssuer())
                    .as("Издатель сертификата")
                    .isEqualTo(expectedData.getCertIssuer());

            softAssertions().assertThat(certAttrsItem.getCertSubject())
                    .as("Субъект сертификата")
                    .isEqualTo(expectedData.getCertSubject());

            String certValidTo = certAttrsItem.getCertValidTo();

            softAssertions().assertThat(certValidTo)
                    .as("Срок действия сертификата")
                    .isNotBlank();

            if (certValidTo != null && !certValidTo.isBlank()) {
                softAssertions().assertThat(OffsetDateTime.parse(certValidTo))
                        .as("Сертификат должен быть действующим")
                        .isAfter(OffsetDateTime.now());
            }

            softAssertions().assertAll();
        });
    }

    public static void assertSignatureCertificateInResponse(
            SignAttrResponseItem signResponse,
            ExpectedCertData expectedData) {

        step("Найти и проверить сертификат подписи", () -> {

            softAssertions().assertThat(signResponse.getAttrs().getCertAttrs())
                    .as("Список сертификатов")
                    .isNotEmpty();

            CertAttrsItem certAttrsItem = signResponse.getAttrs()
                    .getCertAttrs()
                    .stream()
                    .filter(cert -> expectedData.getCertSerialNumber()
                            .equals(cert.getCertSerialNumber()))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError(
                            "Не найден сертификат с серийным номером: "
                                    + expectedData.getCertSerialNumber()
                    ));

            assertSignatureCertificate(certAttrsItem, expectedData);
        });
    }

    public static void checkFileSignatureResponse(Response actualResponse, String expectedSignatureJson) {
        step("Проверить, что приходит ответ от сервера json созданной подписи", () -> {
            ObjectMapper mapper = new ObjectMapper();
            try {
                JsonNode expectedSignatureJsonNode = mapper.readTree(expectedSignatureJson);
                JsonNode actualSignatureJsonNode = mapper.readTree(actualResponse.getBody().asString());
                assertEquals(expectedSignatureJsonNode, actualSignatureJsonNode, "Ответ от сервера не соответствует ожидаемым ЭП файла.");
            } catch (IOException e) {
                throw new RuntimeException("Ошибка при обработке JSON для ЭП файла: " + e.getMessage(), e);
            }
        });
    }

    public static void checkInfoForSign(SignAttrResponse signInfoData,
                                        String expectedCommonName,
                                        String expectedOrganization) {
        step("Проверить аттрибуты полученного сертификата", () -> {
            checkCommonName(signInfoData, expectedCommonName);
            checkOrganization(signInfoData, expectedOrganization);
            assertAll();
        });
    }

    public static void checkCommonName(SignAttrResponse signInfoData, String expectedCommonName) {
        step(format("Проверить имя сертификата 'commonName' '%s' ", expectedCommonName), () -> {
            String actualName = signInfoData.getSignInfos().get(0).getIssuer().getCommonName();
            softAssertions()
                    .assertThat(actualName)
                    .as("Проверить имя сертификата")
                    .withFailMessage("Ожидаемое имя сертификата - %s, фактическое - %s", expectedCommonName, actualName)
                    .isEqualTo(expectedCommonName);
        });
    }

    public static void checkOrganization(SignAttrResponse signInfoData, String expectedOrganization) {
        step(format("Проверить кем выдан сертификат 'commonName' '%s' ", expectedOrganization), () -> {
            String actualOrganization = signInfoData.getSignInfos().get(0).getIssuer().getOrganization();
            softAssertions()
                    .assertThat(actualOrganization)
                    .as("Сертификат выдан")
                    .withFailMessage("Ожидаемое значение - %s, фактическое - %s", expectedOrganization, actualOrganization)
                    .isEqualTo(expectedOrganization);
        });
    }

    public static void checkOriginDn(SignAttrResponse signInfoData, String expectedOriginDn) {
        step(format("Проверить, что originDN соответствует ожидаемому значению '%s' ", expectedOriginDn), () -> {
            String actualOriginDN = signInfoData.getSignInfos().get(0).getIssuer().getOriginDn();

            softAssertions()
                    .assertThat(actualOriginDN)
                    .as("Проверить originDN сертификата")
                    .withFailMessage("Ожидаемый originDN: '%s', фактический: '%s'", expectedOriginDn, actualOriginDN)
                    .isEqualTo(expectedOriginDn);
            assertAll();
        });
    }

    public static ExpectedCertData readExpectedCertDataFromResources(String json) throws JsonProcessingException {
        {
            if (json == null || json.trim().isEmpty()) {
                throw new IllegalArgumentException("JSON строка не может быть null или пустой");
            }

            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(json, ExpectedCertData.class);
        }
    }

}
