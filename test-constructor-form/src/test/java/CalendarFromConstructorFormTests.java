import helpers.junit.annotations.cdp_2.ServiceUser;

@ServiceUser
public class CalendarFromConstructorFormTests {

/*    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Обновление")
    @AllureId("21635")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Изменить календарный справочник")
    @Description("Проверить, что доступно изменение календарного справочника")
    void CalendarFormShouldBeEditable() {
        String pivotInstanceGuid = getPivotInstanceId(valueOf(7932));
        verifyInstanceIdIsValidUuid(pivotInstanceGuid);
        System.out.println(pivotInstanceGuid);*/

    }
//    @Test
//    @AllureId("21555")
//    @Epic("SMART")
//    @Feature("LCS")
//    @Story("Изменения справочника")
//    @Component("Загрузка файла в справочник")
//    @Owner("Soldatov")
//    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
//    @DisplayName("Загрузить файл с расширением .txt в справочник")
//    @Description("Проверить, что можно загрузить текстовый файл")
//    void createAndAddFileToCellDictionary(FormRegistry formRegistry) {
//        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_TXT, EXPECTED_FILE_SIZE, "txt");
//        String expectedPattern = "autotest_[a-f0-9]{4}_\\d{8}_\\d{6}\\.txt";
//
//        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry,
//                DICTIONARY,
//                testData,
//                DEFAULT_ATTRIBUTES,
//                FILE);
//        int dictionaryId = result.getDictionaryId();
//        DictionaryModel model = result.getDictionaryModel();
//
//        addElement(dictionaryId, model, 200);
//        String pivotInstanceGuid = PivotInstanceSteps.getPivotInstanceId(String.valueOf(dictionaryId));
//
//        FileUploadDto request = FileUploadDto.builder()
//                .elementId(1)
//                .attributeId(20)
//                .metaObjectId(dictionaryId)
//                .metaObjectType("Dictionary")
//                .formFile(file)
//                .discriminator("DictionaryFileLinkInfoDto")
//                .build();
//
//        FileUploadResult uploadResponse = loadFileInDictionaryCell("Local", "testFile.txt", request, 200);
//        validateUploadResponse(uploadResponse);
//
//        List<CellPayload> payload = CellPayloadBuilder.newPayload()
//                .withColumn(3)
//                .withRowIndex(0)
//                .withFile(uploadResponse, file)
//                .buildList();
//
//        PivotInstanceDataDto response = writeFileToCell(pivotInstanceGuid, payload, 200);
//        savePivotChanges(pivotInstanceGuid, 200);
//        validateFileUploadResponse(response, expectedPattern);
//        clearTempDirectory(TEMP_PATH);
//    }
