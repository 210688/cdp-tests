package helpers.junit;

import helpers.junit.annotations.Defect;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.lang.reflect.AnnotatedElement;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.qameta.allure.Allure.link;
import static java.util.Optional.ofNullable;

public class DefectExtension implements BeforeTestExecutionCallback {

    @Override
    public void beforeTestExecution(ExtensionContext context) {
        context.getTestMethod().ifPresent(this::processDefectAnnotation);
        context.getTestClass().ifPresent(this::processDefectAnnotation);
    }

    private void processDefectAnnotation(AnnotatedElement element) {
        ofNullable(element.getAnnotation(Defect.class))
                .ifPresent(defect -> Arrays.stream(defect.value())
                        .forEach(this::addDefectLinkToAllure));
    }

    private void addDefectLinkToAllure(String url) {
        String issueId = extractIssueIdFromUrl(url);
        if (issueId != null) {
            link(issueId, "issue", url);
        } else {
            link("unknown-issue", "link", url); // fallback
        }
    }

    private String extractIssueIdFromUrl(String url) {
        // Ищем JIRA-идентификатор (например, CDP-123)
        Pattern pattern = Pattern.compile(".*/([A-Z]+-\\d+).*");
        Matcher matcher = pattern.matcher(url);
        if (matcher.matches()) {
            return matcher.group(1);
        }
        return null;
    }
}