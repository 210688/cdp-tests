package helpers.junit.annotations;

import io.qameta.allure.LabelAnnotation;
import utils.allure.CustomAnnotations;

import java.lang.annotation.*;

import static utils.allure.CustomAnnotations.MODULE_LABEL_NAME;

@Documented
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
@LabelAnnotation(name = MODULE_LABEL_NAME)
public @interface Modules {
    String value();
}

