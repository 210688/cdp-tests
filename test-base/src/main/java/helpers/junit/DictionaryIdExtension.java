//package helpers.junit;
//
//import models.constructorForm.FormDto;
//import org.junit.jupiter.api.extension.*;
//import steps.ConstructorFormSteps;
//
//import static utils.testBase.ConstructorFormTestBase.folderId;
//
//public class DictionaryIdExtension implements BeforeEachCallback, ParameterResolver {
//    private final ConstructorFormSteps steps = new ConstructorFormSteps();
//    private Integer dictionaryId;
//
//    @Override
//    public void beforeEach(ExtensionContext context) {
//        FormDto dictionary = new FormDto()
//                .setCode("dict_autotest_" + (int) (Math.random() * 1000))
//                .setName("Тестовый справочник")
//                .setObjectType("Dictionary")
//                .setParentId(folderId);
//
//       this.dictionaryId = steps.createDictionary(dictionary).getId();
//    }
//
//    @Override
//    public boolean supportsParameter(ParameterContext pCtx, ExtensionContext eCtx) {
//        return pCtx.getParameter().getType() == int.class;
//    }
//
//    @Override
//    public Object resolveParameter(ParameterContext pCtx, ExtensionContext eCtx) {
//        return dictionaryId;
//    }
//}
