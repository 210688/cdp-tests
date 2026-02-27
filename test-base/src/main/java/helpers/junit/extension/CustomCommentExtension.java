package helpers.junit.extension;

import helpers.junit.annotations.Comment;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.util.Optional;

import static io.qameta.allure.Allure.addAttachment;

public class CustomCommentExtension implements TestWatcher {

    @Override
    public void testSuccessful(ExtensionContext context) {
        customComment(context);
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        customComment(context);
    }

    @Override
    public void testAborted(ExtensionContext context, Throwable cause) {
        customComment(context);
    }

    private void customComment(ExtensionContext context) {
        try {
            Optional<Comment> annotation = context.getElement()
                    .flatMap(element -> Optional.ofNullable(element.getAnnotation(Comment.class)));

            annotation.ifPresent(comment -> {
                        String text = String.format(
                                "Описание: %s%nСсылка: %s",
                                comment.description(),
                                comment.issue()
                        );

                        addAttachment("Комментарий к тесту", text);
                    }
            );
        } catch (Exception e) {
            System.err.println("Ошибка при обработке аннотации @Comment: " + e.getMessage());
        }
    }

/*    private void customComment(ExtensionContext context) {
        try {
            Optional<Comment> annotation = context.getElement()
                    .flatMap(element -> Optional.ofNullable(element.getAnnotation(Comment.class)));

            annotation.ifPresent(comment ->
                    addAttachment("Комментарий к тесту", comment.description())
            );
        } catch (Exception e) {
            System.err.println("Ошибка при обработке аннотации @Comment: " + e.getMessage());
        }
    }*/
}
