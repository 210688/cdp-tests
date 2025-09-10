package helpers.junit.annotations;

import io.qameta.allure.LabelAnnotation;
import utils.allure.CustomAnnotations;

import java.lang.annotation.*;

import static utils.allure.CustomAnnotations.COMPONENT_LABEL_NAME;

@Documented
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.TYPE})
@LabelAnnotation(name = COMPONENT_LABEL_NAME)
public @interface Component {
    String value();
}

