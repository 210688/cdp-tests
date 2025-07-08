//package utils.testBase;
//
//import models.constructorForm.FormDto;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.TestInstance;
//import steps.ConstructorFormSteps;
//
//import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
//import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_METHOD;
//import static utils.RandomUtils.getRandomInt;
//import static utils.testBase.ConstructorFormTestBase.folderId;
//
//@TestInstance(PER_CLASS)
//public class DictionaryTestBase extends ConstructorFormTestBase{
//
//    protected Integer dictionaryId;
//    protected FormDto createdDictionary;
//    protected ConstructorFormSteps constructorFormSteps = new ConstructorFormSteps();
//
//    @BeforeEach
//    void initDictionary() {
//        FormDto dictionaryData = new FormDto()
//                .setCode("dict_autotest_" + getRandomInt(3))
//                .setName("Тестовый справочник для автотестов")
//                .setObjectType("Dictionary")
//                .setParentId(folderId);
//
//        createdDictionary = constructorFormSteps.createDictionary(dictionaryData);
//        dictionaryId = createdDictionary.getId();
//    }
//}
//
//
