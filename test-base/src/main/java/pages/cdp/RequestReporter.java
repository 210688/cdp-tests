package pages.cdp;

import models.cdp.reporter.NsiTemplate;
import models.cdp.reporter.Options;
import models.cdp.reporter.RequestWordReporter;

public class RequestReporter {

    public RequestWordReporter getJson() {
        return new RequestWordReporter()
                .setJsonTxt("{\"demo\":{ \"main\": { \"regNumber\": \"DEMO-000001\", \"userAccount\":\"Иванов\", \"objectName\":\"Тестовый объект\" }}}")
                .setRootJsonPath("demo")
                .setOptions(new Options().setPlaceholderCode(""))
                .setNsiTemplate(new NsiTemplate().setTemplateCode("demoOrder"));
    }
}