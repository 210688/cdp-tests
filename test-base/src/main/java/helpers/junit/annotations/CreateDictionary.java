/*package helpers.junit.annotations;

import helpers.junit.extension.DictionaryExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@ExtendWith(DictionaryExtension.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE, ElementType.METHOD})
public @interface CreateDictionary {
    String name() default "Тестовый справочник";
    String prefix() default "dict_autotest_";
}*/

// TODO: Перевести создание тестовых данных на JUnit Extension