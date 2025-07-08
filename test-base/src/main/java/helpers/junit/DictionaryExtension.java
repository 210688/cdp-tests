package helpers.junit;

import helpers.junit.annotations.CreateDictionary;
import models.constructorForm.FormDto;
import org.junit.jupiter.api.extension.*;
import org.junit.platform.commons.support.AnnotationSupport;
import steps.ConstructorFormSteps;
import utils.testBase.ConstructorFormTestBase;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import static java.util.concurrent.ThreadLocalRandom.current;
import static utils.RandomUtils.getRandomInt;
import static utils.testBase.ConstructorFormTestBase.folderId;

public class DictionaryExtension implements BeforeEachCallback, ParameterResolver {
    private final ConstructorFormSteps steps = new ConstructorFormSteps();
    private Integer dictionaryId;

    @Override
    public void beforeEach(ExtensionContext context) {
        // Проверяем наличие аннотации
        Optional<CreateDictionary> annotation = context.getElement()
                .flatMap(el -> AnnotationSupport.findAnnotation(el, CreateDictionary.class));

        if (annotation.isEmpty()) return;

        CreateDictionary config = annotation.get();

        FormDto dictionary = new FormDto()
                .setCode(config.prefix() + getRandomInt(3))
                .setName(config.name())
                .setObjectType("Dictionary")
                .setParentId(ConstructorFormTestBase.folderId);

        //this.dictionaryId = steps.createDictionary(dictionary).getId();
    }

    @Override
    public boolean supportsParameter(ParameterContext pCtx, ExtensionContext eCtx) {
        return (pCtx.getParameter().getType() == int.class ||
                pCtx.getParameter().getType() == Integer.class)
                && pCtx.getParameter().isNamePresent()
                && pCtx.getParameter().getName().matches("dictionary|dict|dictionaryId|dictId");
    }

    @Override
    public Object resolveParameter(ParameterContext pCtx, ExtensionContext eCtx) {
        if (dictionaryId == null) {
            throw new ExtensionConfigurationException("Dictionary не был создан. Проверьте @CreateDictionary");
        }
        return dictionaryId;
    }
}
