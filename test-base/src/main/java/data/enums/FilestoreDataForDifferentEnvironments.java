package data.enums;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

import static config.ConfigHelper.projectConfig;

public class FilestoreDataForDifferentEnvironments {
    private static final Logger logger = LoggerFactory.getLogger(FilestoreDataForDifferentEnvironments.class);

    private static final String ADDRESSES_ID_DOCUMENT = "ADDRESSES_ID_DOCUMENT";
    private static final String FOLDER_ID = "FOLDER_ID";
    private static final String FOLDER_ID_SIGN = "SIGN_FOLDER_ID";
    private static final String FILES_ID_INFO = "FILES_ID_INFO";
    private static final String LIST_SIGN_FILE = "LIST_SIGN_FILE";
    private static final String FILES_ID_SEARCH = "FILES_ID_SEARCH";
    private static final String FILES_ID_SIGN_ALL = "FILES_ID_SIGN_ALL";
    private static final String ONE_SIGN_IN_FILE = "ONE_SIGN_IN_FILE";
    private static final String SIGN_DOWNLOAD = "SIGN_DOWNLOAD";
    private static final String SIGN_ID_DOWNLOAD = "SIGN_ID_DOWNLOAD";
    private static final String PARENT_FOLDER_ID = "PARENT_FOLDER_ID";
    private static final String CREATE_SIGN_FILE = "CREATE_SIGN_FILE";
    private static final String DOUBLE_FILE_ID = "DOUBLE_FILE_ID";
    private static final String SAVE_SIGN = "SAVE_SIGN";
    private static final String COPY_FILE_ID = "COPY_FILE_ID";
    private static final String RENAME_FILE_ID = "RENAME_FILE_ID";
    private static final String FILE_ID_PDF = "FILE_ID_PDF";
    private static final String FILE_ID_PDF_2 = "FILE_ID_PDF_2";
    private static final String FILE_LIST_SIGN = "FILE_LIST_SIGN";
    private static final String ENHANCE_SIGN = "ENHANCE_SIGN";
    private static final String CONVERTER_PDF = "CONVERTER_PDF";
    private static final String FILE_ID_CONVERTER = "FILE_ID_CONVERTER";
    private static final String FOLDER_ID_TO_FILE_IN_MASK = "FOLDER_ID_TO_FILE_IN_MASK";
    private static final String FOLDER_ID_TO_COPY_FILE = "FOLDER_ID_TO_COPY_FILE";
    private static final String FILE_ID_FOR_ADD_PDF_PREVIEW = "FILE_ID_FOR_ADD_PDF_PREVIEW";
    private static final String FOLDER_ID_REPORTER = "FOLDER_ID_REPORTER";
    private static final String APPEND_PDF_PAGES_FILE_ID_1 = "APPEND_PDF_PAGES_FILE_ID_1";
    private static final String APPEND_PDF_PAGES_FILE_ID_2 = "APPEND_PDF_PAGES_FILE_ID_2";
    private static final String FILE_ID_HTML_SAVE = "FILE_ID_HTML_SAVE";
    private static final String FILE_ID_WORD_SAVE = "FILE_ID_WORD_SAVE";
    private static final String FILE_ID_PDF_SAVE = "FILE_ID_PDF_SAVE";
    private static final String FILE_ID_BLANK_DOCUMENT = "FILE_ID_BLANK_DOCUMENT";
    private static final String REPORT_FOLDER_ID = "REPORT_FOLDER_ID";
    private static final String NOT_VALID_ID = "NOT_VALID_ID";
    private enum Environment {
        STAGE, PREPROD, PROD
    }

    private static final Map<Environment, Map<String, String>> environmentIdValues = new HashMap<>();

    static {
        environmentIdValues.put(Environment.STAGE, createEnvironmentValuesForStage());
        environmentIdValues.put(Environment.PREPROD, createEnvironmentValuesForPreProd());
        environmentIdValues.put(Environment.PROD, createEnvironmentValuesForProd());
    }

    public static Map<String, String> createEnvironmentValuesForStage() {
        Map<String, String> values = new HashMap<>();
        values.put(ADDRESSES_ID_DOCUMENT, "63ed255c-94e3-40c9-a9ff-54d1412890b0");
        values.put(FOLDER_ID, "b7dea9f9-2310-4454-bdc6-9a029518b27a");
        values.put(FOLDER_ID_REPORTER, "fb354e62-d97b-4bb1-beed-a986a7b2f135");
        values.put(FOLDER_ID_TO_COPY_FILE, "67a480ba-51dd-44eb-901a-c8e35ab1a771");
        values.put(FOLDER_ID_SIGN, "e4879f71-ec27-4295-9520-dbd2fa5a7d48");
        values.put(FOLDER_ID_TO_FILE_IN_MASK, "fdba0b6e-6096-41e0-9a75-fef1b0d2f3b7");
        values.put(FILES_ID_INFO, "625eeb69-a690-45f7-a34d-83d70b009161");
        values.put(LIST_SIGN_FILE, "9a452b1f-3a85-4b52-a8d0-bd2be3132ef9");
        values.put(FILES_ID_SEARCH, "6736c5d4-3e9d-490d-b792-6335ea7d913b");
        values.put(FILES_ID_SIGN_ALL, "981d4afd-1a8a-48d2-b047-ef28e7883240");
        values.put(SIGN_DOWNLOAD, "a0b8d3a8-9353-4a1a-ba10-0e8cbb775ef0");
        values.put(SIGN_ID_DOWNLOAD, "819b433a-4c81-4135-879c-33afceb439c8");
        values.put(RENAME_FILE_ID, "c3c9065f-eb33-4684-8706-02483455a7d2");
        values.put(PARENT_FOLDER_ID, "e666f9f3-ac38-4c66-a7ea-d3e9c4e36130");
        values.put(CREATE_SIGN_FILE, "e03adacb-5819-4188-97c0-2a165b4f2d8f");
        values.put(FILE_ID_PDF, "92d3c69e-cb83-48a7-bcd9-5a210a35631f");
        values.put(SAVE_SIGN, "5538b582-425c-4dca-837f-1bb917851587");
        values.put(ONE_SIGN_IN_FILE, "0140d09f-470e-4db3-8401-12acc2e4fc12");
        values.put(COPY_FILE_ID, "6dbe8c1a-efdb-4b97-88f9-941587f01574");
        values.put(FILE_LIST_SIGN, "36fbbc2c-bbe3-4a41-8fbd-329fab5696ce");
        values.put(ENHANCE_SIGN, "7ed67403-a762-4166-9435-9cf8a6a227b8");
        values.put(FILE_ID_CONVERTER, "8a07aa8c-e5bb-4871-94b7-b41053d6b8d3");
        values.put(FILE_ID_FOR_ADD_PDF_PREVIEW, "1fbf54ca-31db-4218-9a56-d77ebc7c6685");
        values.put(APPEND_PDF_PAGES_FILE_ID_1, "b7b0c03a-a255-4ae4-8b7b-da71326049f8");
        values.put(APPEND_PDF_PAGES_FILE_ID_2, "d11c42e2-8261-474c-a7e9-01e198b75770");
        values.put(FILE_ID_PDF_SAVE, "ce662814-a241-4dd9-a5b3-c06497494a79");
        values.put(FILE_ID_HTML_SAVE, "13f88085-93fc-4e26-ab67-b866d7ffb579");
        values.put(FILE_ID_WORD_SAVE, "3e125705-27bb-4a72-9b7e-ddd4902d79a5");
        values.put(FILE_ID_BLANK_DOCUMENT, "3ab40074-c302-4626-8381-6ee40db3842b");
        values.put(REPORT_FOLDER_ID, "97c72c7a-925d-4623-87e9-c44099d39a2c");
        values.put(NOT_VALID_ID, "97c72c4d-925d-4623-87e7-c44099d39dt5");
        return values;
    }

    public static Map<String, String> createEnvironmentValuesForPreProd() {
        Map<String, String> values = new HashMap<>();
        values.put(ADDRESSES_ID_DOCUMENT, "0616e874-7bb2-4fa8-80f7-fae6f52a99c1");
        values.put(FOLDER_ID, "887c116b-7e20-44b5-a32f-166cf623f8c6");
        values.put(FOLDER_ID_TO_FILE_IN_MASK, "887c116b-7e20-44b5-a32f-166cf623f8c6");
        values.put(FOLDER_ID_TO_COPY_FILE, "fa15b2bb-1aba-4f56-bde5-7a2c830b4dee");
        values.put(FOLDER_ID_REPORTER, "81d04588-daa2-43c7-aeb4-f92655f8a5f4");
        values.put(FOLDER_ID_SIGN, "5d06897b-0534-41a5-92ef-f0568eb27f26");
        values.put(FILES_ID_SIGN_ALL, "0eaa9f6e-7e3d-42b7-b8e3-4ff0e4fe7ddc");
        values.put(FILES_ID_INFO, "95dae19e-fa9a-43dd-b986-5a01b2ec662a");
        values.put(LIST_SIGN_FILE, "6a84db76-f17a-4453-862d-292df6bd6e11");
        values.put(FILES_ID_SEARCH, "4dd334ab-200f-40fb-b190-6337eb48bb3c");
        values.put(SIGN_DOWNLOAD, "e4197833-2100-4670-aec2-1d5be97873d7");
        values.put(SIGN_ID_DOWNLOAD, "2bef9062-ea08-475c-888e-7f677f32eeb1");
        values.put(PARENT_FOLDER_ID, "4e6371d4-67d5-4061-9531-c1fa0bbb9739");
        values.put(CREATE_SIGN_FILE, "ea47af18-e121-433c-b3c7-467c49121425");;
        values.put(ONE_SIGN_IN_FILE, "529d26bd-4a66-49bc-8045-9b2a7bb4a176");
        values.put(COPY_FILE_ID, "b0c8bd9e-1964-4ffc-b0c1-4b2de520014b");
        values.put(SAVE_SIGN, "1f266f3e-18f9-45e9-bd2d-97c85f1e4c47");
        values.put(RENAME_FILE_ID, "c3c9065f-eb33-4684-8706-02483455a7d2");
        values.put(FILE_LIST_SIGN, "1b6d6116-1dcb-484c-bd25-e5e6a76a33aa");
        values.put(ENHANCE_SIGN, "05c2e6c6-6f7c-4715-a8fd-e1df47c867b0");
        values.put(CONVERTER_PDF, "ee7176ae-54f2-41f9-aa60-3f97fa145309");
        values.put(FILE_ID_CONVERTER, "639e851f-7aa8-440b-880b-7de11451afbc");
        values.put(FILE_ID_FOR_ADD_PDF_PREVIEW, "5056c95c-b1fb-400e-8fb7-7e98ee2bb5e0");
        values.put(FILE_ID_HTML_SAVE, "f2b38482-a1cf-4f52-8cdd-763fbbbfa295");
        values.put(FILE_ID_WORD_SAVE, "7e74f9dd-351c-4e4b-9c5b-5893c259e990");
        values.put(FILE_ID_PDF_SAVE, "cdc5b7dd-926f-48bf-85cf-3c43252d3d06");
        values.put(FILE_ID_BLANK_DOCUMENT, "b03f6f31-7bb7-424c-97cd-992cea9a5e61");
        values.put(APPEND_PDF_PAGES_FILE_ID_1, "17640f89-1afb-4404-9cc2-2903ba04a144");
        values.put(APPEND_PDF_PAGES_FILE_ID_2, "1661288b-7b24-43a4-90fa-ac3a72cb3988");
        values.put(REPORT_FOLDER_ID, "9eaf00bb-33b6-4569-bcae-fdca82b18d18");
        values.put(NOT_VALID_ID, "97c72c4d-925d-4623-87e7-c44099d39dt5");
        return values;
    }

    public static Map<String, String> createEnvironmentValuesForProd() {
        Map<String, String> values = new HashMap<>();
        values.put(ADDRESSES_ID_DOCUMENT, "");
        values.put(FOLDER_ID, "998eee4c-0f81-4c8f-8784-64a004c5c6a6");
        values.put(FOLDER_ID_SIGN, "d0e57b25-b769-4104-bd47-db3adc0b25e4");
        values.put(FOLDER_ID_REPORTER, "34fe49b3-efb9-4cca-9c8f-a52ebceb8517");
        values.put(FOLDER_ID_TO_FILE_IN_MASK, "352870f5-2396-4c78-854e-ab6fd8ea5e1c");
        values.put(FOLDER_ID_TO_COPY_FILE, "a2da5017-3964-4b12-a933-e71413c59671");
        values.put(FILES_ID_INFO, "6c00610c-0cbf-47fd-8b4b-dc28278ca166");
        values.put(FILES_ID_SIGN_ALL, "e397d191-7539-40f5-bb44-cda8628789e0");
        values.put(LIST_SIGN_FILE, "1307141d-efea-4b88-9a88-8414eacdebb8");
        values.put(ONE_SIGN_IN_FILE, "2e2f5684-d169-45a4-bb91-ea75c983b2e1");
        values.put(FILES_ID_SEARCH, "104b6335-037c-4a08-9216-bc102a7eda63");
        values.put(SAVE_SIGN, "045207db-fad8-477d-bb41-ca1e63d37a15");
        values.put(SIGN_DOWNLOAD, "a16e91c3-2e6a-4166-801a-95969582f24b");
        values.put(SIGN_ID_DOWNLOAD, "90ddee27-9851-44e1-b797-ed03453386a2");
        values.put(CREATE_SIGN_FILE, "66fa63e8-8e4e-4f12-8090-34b6ef814b63");
        values.put(COPY_FILE_ID, "e5b77ee6-6b42-48ae-9375-77170e5b5589");
        values.put(FILE_LIST_SIGN, "928d10ae-d494-4c54-8edb-927bbc76245d");
        values.put(ENHANCE_SIGN, "5340e1c6-1627-462e-a034-e10786f8f3e4");
        values.put(FILE_ID_CONVERTER, "6c00610c-0cbf-47fd-8b4b-dc28278ca166");
        values.put(APPEND_PDF_PAGES_FILE_ID_1, "2b64506a-beb6-4097-aa59-3f6338e6300a");
        values.put(APPEND_PDF_PAGES_FILE_ID_2, "2bbb27d3-2bda-4eea-b575-45034a26a73b");
        values.put(FILE_ID_PDF_SAVE, "2ab7d853-647e-4be7-a63a-faa1d24d3238");
        values.put(FILE_ID_HTML_SAVE, "a05247ae-5fdf-4f41-ac4e-bc255ad4b45c");
        values.put(FILE_ID_WORD_SAVE, "5a06a6bc-d136-4581-b4f1-4eb161e5a4b1");
        values.put(FILE_ID_FOR_ADD_PDF_PREVIEW, "a8312862-1957-401f-839e-69acdccee9d3");
        values.put(FILE_ID_BLANK_DOCUMENT, "03a2a901-a38a-41f9-9efd-5636371dd17c");
        values.put(REPORT_FOLDER_ID, "ec71e1aa-ec6d-4d43-a292-ca5bb6407629");
        values.put(NOT_VALID_ID, "97c72c4d-925d-4623-87e7-c44099d39dt5");
        return values;
    }

    public static String getIdValue(String key) {
        String env  = projectConfig().environment();
        Environment environment;

        try {
            environment = Environment.valueOf(env.toUpperCase());
        } catch (IllegalArgumentException e) {
            logger.error("Неизвестное окружение: {}", env);
            return "Окружение отсутствует";
        }

        Map<String, String> values = environmentIdValues.get(environment);

        if (values == null) {
            logger.error("Не найдены значения для окружения: {}", environment);
            return "Значения для окружения отсутствуют";
        }

        String value = values.get(key);
        if (value == null) {
            logger.warn("Ключ '{}' отсутствует в окружении '{}'", key, environment);
            return "Key отсутствует";
        }

        return value;
    }

    public static void overrideIdValue(String key, String newValue) {
        String env = projectConfig().environment();
        Environment environment;

        try {
            environment = Environment.valueOf(env.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Неизвестное окружение: " + env, e);
        }

        Map<String, String> values = environmentIdValues.get(environment);
        if (values == null) {
            throw new IllegalStateException("Значение окружения не найдены: " + environment);
        }

        values.put(key, newValue);
    }
}