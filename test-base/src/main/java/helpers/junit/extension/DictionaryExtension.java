//package helpers.junit.extension;
//
//import helpers.junit.annotations.CreateDictionary;
//import models.constructorForm.SuccessObjectDto;
//import org.junit.jupiter.api.extension.*;
//import org.junit.platform.commons.support.AnnotationSupport;
//import steps.ConstructorFormSteps;
//import utils.RandomUtils;
//import utils.testBase.ConstructorFormTestBase;
//
//import java.util.Optional;
//
//import static utils.RandomUtils.randomDigits;
//
//public class DictionaryExtension implements BeforeEachCallback, ParameterResolver {
//    private final ConstructorFormSteps steps = new ConstructorFormSteps();
//    private Integer dictionaryId;
//
//    @Override
//    public void beforeEach(ExtensionContext context) {
//        Optional<CreateDictionary> annotation = context.getElement()
//                .flatMap(el -> AnnotationSupport.findAnnotation(el, CreateDictionary.class));
//
//        if (annotation.isEmpty()) return;
//
//        CreateDictionary config = annotation.get();
//
//        SuccessObjectDto dictionary = new SuccessObjectDto()
//                .setCode(config.prefix() + RandomUtils.randomDigits(3))
//                .setName(config.name())
//                .setObjectType("Dictionary")
//                .setParentId(ConstructorFormTestBase.folderId);
//    }
//
//    @Override
//    public boolean supportsParameter(ParameterContext pCtx, ExtensionContext eCtx) {
//        return (pCtx.getParameter().getType() == int.class ||
//                pCtx.getParameter().getType() == Integer.class)
//                && pCtx.getParameter().isNamePresent()
//                && pCtx.getParameter().getName().matches("dictionary|dict|dictionaryId|dictId");
//    }
//
//    @Override
//    public Object resolveParameter(ParameterContext pCtx, ExtensionContext eCtx) {
//        if (dictionaryId == null) {
//            throw new ExtensionConfigurationException("Dictionary не был создан. Проверьте @CreateDictionary");
//        }
//        return dictionaryId;
//    }
//}
// TODO: Перевести создание тестовых данных на JUnit Extension