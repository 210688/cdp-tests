package helpers.junit.annotations;

import helpers.junit.DictionaryCleanupExtension;
import org.junit.jupiter.api.extension.ExtendWith;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@ExtendWith(DictionaryCleanupExtension.class)
@Target({METHOD})
@Retention(RUNTIME)
public @interface CleanupDictionaryAfter {
    String value();
}
