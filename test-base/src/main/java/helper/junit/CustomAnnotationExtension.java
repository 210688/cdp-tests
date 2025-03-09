package helper.junit;

import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.util.Optional;

import static io.qameta.allure.Allure.addAttachment;

public class CustomAnnotationExtension implements TestWatcher {

    @Override
    public void testSuccessful(ExtensionContext context) {
        handleAnnotation(context);
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        handleAnnotation(context);
    }

    public void testAborted(ExtensionContext context, Throwable cause) {
        handleAnnotation(context);
    }

    private void handleAnnotation(ExtensionContext context) {
        Optional<Annotation> annotation = context.getElement()
                .map(e -> e.getAnnotation(Annotation.class));
        annotation.ifPresent(myCustomAnnotation ->
                addAttachment("Аннотация для теста", myCustomAnnotation.value()));
    }
}
