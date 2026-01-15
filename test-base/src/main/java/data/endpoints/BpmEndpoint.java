package data.endpoints;

import lombok.Getter;

@Getter
public enum BpmEndpoint {
    BPM_GET_ALL_TASKS_USER("app/sys/bpm/user/tasks?login({user}"),
    BPM_RUNTIME_TASKS_TASK_ID("app/sys/bpm/runtime/tasks/"),
    BPM_TASKS_TAKEON_TASK_ID("app/sys/bpm/tasks/takeon/"),
    BPM_TASK_TAKEOFF_TASK_ID("app/sys/bpm/tasks/takeoff/"),
    BPM_INFO_SERVER_VERSION("app/sys/bpm/info/serverVersion"),
    BPM_BP_DEFINITIONS_VERSIONS_INFO("app/sys/bpm/bpdefinitions/sysreg_Libs/versions/info"),
    BPM_BP_DEFINITIONS_INFO("app/sys/bpm/bpdefinitions/"),
    BPM_BP_DEFINITIONS_BPMN("app/sys/bpm/bpdefinitions/"),
    BPM_BP_DEFINITIONS_PREFIXES_RELOAD("app/sys/bpm/bpdefinitions/prefixes/reload"),
    BPM_BP_DEFINITIONS_QUERY("app/sys/bpm/bpdefinitions/query?processDefinitionKeyLike="),
    BPM_MY_TASKS_IDS("app/sys/bpm/bpmytasks/ids"),
    BPM_JAVA_DELEGATE("app/sys/bpm/javaDelegate/delegates"),
    BPM_JAVA_DELEGATE_LISTENERS("app/sys/bpm/javaDelegate/listeners"),
    BPM_BP_DEFINITIONS("app/sys/bpm/bpdefinitions/processInstance/"),
    BPM_DEFINITIONS_FORMS("app/sys/bpm/bpdefinitions/"),
    BPM_DEFINITIONS("app/sys/bpm/bpdefinitions/"),
    BPM_DEFINITIONS_INFO("app/sys/bpm/bpdefinitions/info"),
    BPM_DEFINITIONS_CHECK_BP_VERSION("app/sys/bpm/bpdefinitions/checkBPVersion"),
    BPM_DEFINITIONS_DIAGRAM("app/sys/bpm/bpdefinitions/"),
    BPM_BP_STATS_PROCESS_DEFINITIONS_QUERY("app/sys/bpm/bpstats/processDefinitions/query"),
    BPM_DEFINITIONS_FORM_KEYS("app/sys/bpm/bpdefinitions/"),
    BPM_INFO_SYSTEM("app/sys/bpm/info/system/"),
    BPM_BP_STATS_VERSION("app/sys/bpm/bpstats/processDefinition/"),
    BPM_BP_DEFINITIONS_PREFIXES("app/sys/bpm/bpdefinitions/prefixes"),
    BPM_BP_STATS_PROCSESS_DEFINITION("app/sys/bpm/bpstats/processDefinition/"),

    BPM_BP_DEFINITIONS_DEPLOYMENT_INFO("app/sys/bpm/bpdefinitions/"),
    BPM_BP_DEFINITIONS_EXTERNAL("app/sys/bpm/bpdefinitions/"),
    BPM_BP_DEFINITIONS_LAST_VERSION("app/sys/bpm/bpdefinitions/"),
    BPM_MANAGER_BPMYTASKS("app/sys/bpm-manager/bpmytasks/recompile/apgr");

    private final String url;

    BpmEndpoint(String url) {
        this.url = url;
    }

    public String getUrl() {
        return url;
    }
}
