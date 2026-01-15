package helpers.junit.extension;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import static utils.FileUtils.DocumentResourceValidator.validateAllDocumentValues;

public class ResourceValidationExtension implements BeforeAllCallback {

    @Override
    public void beforeAll(ExtensionContext context) throws Exception {
        validateAllDocumentValues();
    }
}
