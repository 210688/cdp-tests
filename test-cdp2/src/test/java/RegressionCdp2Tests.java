import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import static authorization.AuthorizationSpec.getAuthorizationBearTokenForCdp;
import static helper.BaseApiSteps.checkStatusCode;

public class RegressionCdp2Tests {

    @Test
    void getSource() {
        Response response = getAuthorizationBearTokenForCdp()
                .get("camunda7-integration/api/CamundaDataSources/GetSources")
                .then()
                .extract().response();
        checkStatusCode(response.statusCode(), 200);
    }
}
