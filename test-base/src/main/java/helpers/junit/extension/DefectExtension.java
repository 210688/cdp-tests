package helpers.junit.extension;

import helpers.junit.annotations.Defect;
import org.junit.jupiter.api.extension.BeforeTestExecutionCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.lang.reflect.AnnotatedElement;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static io.qameta.allure.Allure.link;
import static java.util.Optional.ofNullable;

import io.qameta.allure.Allure;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.TestWatcher;

import java.lang.annotation.*;
import java.lang.reflect.AnnotatedElement;
import java.util.Arrays;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DefectExtension implements TestWatcher {

    @Override
    public void testSuccessful(ExtensionContext context) {
        processDefectAnnotation(context);
    }

    @Override
    public void testFailed(ExtensionContext context, Throwable cause) {
        processDefectAnnotation(context);
    }

    private void processDefectAnnotation(ExtensionContext context) {
        context.getTestMethod()
                .ifPresent(this::processDefectAnnotation);

        context.getTestClass()
                .ifPresent(this::processDefectAnnotation);
    }

    private void processDefectAnnotation(AnnotatedElement element) {
        Optional.ofNullable(element.getAnnotation(Defect.class))
                .ifPresent(defect -> Arrays.stream(defect.value())
                        .forEach(this::addDefectLinkToAllure));
    }

    private void addDefectLinkToAllure(String url) {
        String issueId = extractIssueIdFromUrl(url);
        if (issueId != null) {
            Allure.link(issueId, url);
        } else {
            Allure.link("unknown-issue", url);
        }
    }

    private String extractIssueIdFromUrl(String url) {
        Pattern pattern = Pattern.compile(".*/([A-Z]+-\\d+).*");
        Matcher matcher = pattern.matcher(url);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return null;
    }
}
