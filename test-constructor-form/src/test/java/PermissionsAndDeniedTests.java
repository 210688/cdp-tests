import api.steps.constructor_form.FormRegistry;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import io.qameta.allure.*;
import models.constructorForm.FormSetupResult;
import models.constructorForm.permissions.PermissionObject;
import models.constructorForm.permissions.PermissionsDtoItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static helpers.constructorForm.ModelHelper.setupTestDictionaryWithCleanup;
import static helpers.constructorForm.ModelHelper.setupTestDictionaryWithoutCleanup;
import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
import static steps.AssertionService.checkContainsPermission;
import static steps.ConstructorFormSteps.addDictionaryReadAccess;
import static steps.ConstructorFormSteps.getUserAccessRightToTheObject;

@DeleteObjectFromCreate
public class PermissionsAndDeniedTests {

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Права и доступы")
    @Component("Выдача прав")
    @AllureId("31627")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Выдача прав на чтение справочника тестову пользователю")
    @Description("Проверить права тестового пользователя на чтение справочника")
    void grantReadAccessDictionaryUser(FormRegistry formRegistry) {
        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry, DICTIONARY);
        int dictionaryId = result.getDictionaryId();
        PermissionsDtoItem item = new PermissionsDtoItem()
                .setSubjectId("cdp_autotest")
                .setPermissions("Read")
                .setPermissionObject(new PermissionObject()
                        .setDiscriminator("SimplePermissionObjectDto")
                        .setMetaObjectId(dictionaryId));
        List<PermissionsDtoItem> payload = Collections.singletonList(item);
        addDictionaryReadAccess(payload, 200);
        List<PermissionsDtoItem> responseItems = getUserAccessRightToTheObject(String.valueOf(dictionaryId), 200);
        checkContainsPermission(responseItems, "cdp_autotest", "Read");
        //deleteAllAccessToObject(String.valueOf(dictionaryId), 200);

    }
}



