package data.endpoints;

import lombok.Getter;

@Getter
public enum MdmEndpoint {

    GET_ELEMENT_DICT("mdm/api/v2/dictionary/dto/"),
    SAVE_OR_EDIT_DICT("app/sys/mdm/api/v1/nsi/meta/dict/save"),
    INFO_AS_DICT("app/sys/mdm/api/v1/nsi/dict/{dict_code}"),
    WEEK_STATUS_DATE("app/sys/mdm/api/v1/businessCalendar/isRedDay/{weekDate}"),
    MDM_GET_ELEMENT_DICT("mdm/api/v2/dictionary/dto/"),
    MDM_SAVE_OR_EDIT_DICT("app/sys/mdm/api/v1/nsi/meta/dict/save"),
    MDM_INFO_AS_DICT("app/sys/mdm/api/v1/nsi/dict/"),
    //MDM_INFO_AS_DICT("app/sys/mdm/api/v1/nsi/dict/{dict_code}"),
    MDM_EDIT_DATA_USER_ENDPOINT("app/sys/mdm/api/v1/openldap/saveUser"),
    MDM_ELK_MDM_SSOID_ORG("app/sys/elk/mos.ru/mdm/ssoid/"),
    MDM_SAVE_USER("app/sys/mdm/api/v1/openldap/saveUser"),
    MDM_USER("app/sys/mdm/api/v1/openldap/user/"),
    MDM_BLOCK_ACCOUNT("app/sys/mdm/api/v1/openldap/blockAccount"),
    MDM_DICTIONARY("app/sys/mdm/api/v2/dictionary/dto/Navigator"),
    MDM_OPENLDAP_ENDPOINT("mdm/api/v1/openldap/"),
    MDM_FIND_USERS_MIN("app/sys/mdm/api/v1/openldap/findUsersMin"),
    MDM_API_V1_STATUS_USERS_COUNT("app/sys/mdm/api/v1/stats/usersCount"),
    MDM_USER_COUNT_ENDPOINT("app/sys/mdm/api/v1/stats/usersCount?createDateFrom=2024-04-10&createDateTo=2024-04-15"),
    MDM_API_V1_NSI_DICT_REMOVE("app/sys/mdm/api/v1/nsi/dict/remove/"),
    MDM_API_V1_NSI_DICT_SAVE("app/sys/mdm/api/v1/nsi/dict/save/"),
    MDM_API_V1_NSI_DICT_INCREMENT("app/sys/mdm/api/v1/nsi/dict/increment/export"),
    MDM_API_V1_BUSINESSCALENDAR("app/sys/mdm/api/v1/businessCalendar/calcDuration/"),
    MDM_API_V1_DELEGATE_RULES_ACTUAL("app/sys/mdm/api/v1/delegate/rules/to/"),
    MDM_API_V1_USERS("app/sys/mdm/api/v1/users"),
    MDM_API_V1_USERS_FILTER("app/sys/mdm/api/v1/users/filter?attrs("),
    MDM_API_V2_USERS_FILTER("app/sys/mdm/api/v2/users/filter?suppressErrors(false"),
    MDM_API_V1_USERS_PARAMETRS("app/sys/mdm/api/v1/users"),
    MDM_API_V2_USERS_PARAMETRS("app/sys/mdm/api/v2/users"),
    MDM_API_V1_NSI_DICT_ELEMENTS("app/sys/mdm/api/v1/nsi/dict/elements/"),
    MDM_API_V1_NSI_DICT_META_BY_NICK("app/sys/mdm/api/v1/nsi/dict/meta/byNick/"),
    MDM_API_V1_NSI_DICT_META_BY_NICKS("app/sys/mdm/api/v1/nsi/dict/meta/byNicks/"),
    MDM_API_V1_DICTIONARY_DTO("app/sys/mdm/api/v1/dictionary/dto/"),
    MDM_API_V1_USERS_USER_PHOTO("app/sys/mdm/api/v1/users/userPhoto/"),
    MDM_API_V1_DELEGATE_RULES_ALL("app/sys/mdm/api/v1/delegate/rules/all/"),
    MDM_API_V1_NSI_DICT_BY_ID("app/sys/mdm/api/v1/nsi/dict/autotests25/byId/"),
    MDM_API_LOG_ROW("app/sys/mdm/log/row/"),
    MDM_API_V1_USERS_USER_PHOTOS("app/sys/mdm/api/v1/users/userPhotos?logins="),
    MDM_API_V1_BUSINESS_CALENDAR_DAY("app/sys/mdm/api/v1/businessCalendar/isWorkDay/"),
    MDM_API_V1_BUSINESS_CALENDAR_ADD_WORK_HOURS("app/sys/mdm/api/v1/businessCalendar/addWorkHours/"),
    MDM_API_V1_BUSINESS_CALENDAR_ADD_WORK_DAYS("app/sys/mdm/api/v1/businessCalendar/addWorkDays/"),
    MDM_API_V1_NOW_OFFSET("app/sys/mdm/api/v1/now/offset/"),
    MDM_API_V1_NSI_DICT_LIST_ALL("app/sys/mdm/api/v1/nsi/dict/list/all"),
    MDM_API_V1_NSI_DICT_LIST_FIND_BY_NAME_LIKE("app/sys/mdm/api/v1/nsi/dict/list/findByNameLike/"),
    MDM_API_V1_NSI_META_DICT("app/sys/mdm/api/v1/nsi/meta/dict/"),
    MDM_API_V1_DICTIONARY_DTO_BY_IDS("app/sys/mdm/api/v1/dictionary/dto/"),
    MDM_API_V2_DICTIONARY_DTO_BY_IDS("app/sys/mdm/api/v2/dictionary/dto/"),
    MDM_API_V1_DICT_EXEL("app/sys/mdm/api/v1/nsi/dict/excel/"),
    MDM_API_V1_USERS_GROUPS("app/sys/mdm/api/v1/users/groups/"),
    MDM_API_V1_USERS_GROUP("app/sys/mdm/api/v1/users/group/"),
    MDM_API_V1_DATE_TIME("app/sys/mdm/api/v1/datetime/date/"),
    MDM_API_V1_DATE_TIME_TO_ZONED("app/sys/mdm/api/v1/datetime/date/"),
    MDM_API_V1_DATE_TIME_TO_ZONE_DATE_TIME("app/sys/mdm/api/v1/datetime/zonedDateTime/"),
    MDM_API_V1_DATE_TIME_LOCAL("app/sys/mdm/api/v1/datetime/localDateTime/"),
    MDM_API_V1_DATE_TIME_ZONE("app/sys/mdm/api/v1/datetime/zonedDateTime/"),
    MDM_UNBLOCK_ACCOUNT("mdm/api/v1/openldap/unblockAccount"),
    MDM_API_V1_BUSINESS_CALENDAR("app/sys/mdm/api/v1/businessCalendar/closestWorkDay/"),
    MDM_API_V1_BUSINESS_CALENDAR_WORKING_DATE_2400("app/sys/mdm/api/v1/businessCalendar/workingDate2400/"),

    MDM_CHECK_USER_GROUP("app/sys/mdm/api/v1/users/userGroups/"),

    MDM_OPEN_LDAP("mdm/api/v1/openldap/user/test_generate/"),
    MDM_API_V1_NOW_ZONE("app/sys/mdm/api/v1/now/zone/"),
    MDM_API_V2_USERS_USER_BY_EMAIL("app/sys/mdm/api/v2/users/user/byEmail/"),
    MDM_API_V1_USERS_USER_LOGIN("app/sys/mdm/api/v1/users/user/"),
    MDM_API_V2_USERS_USER_LOGIN("app/sys/mdm/api/v2/users/user/"),
    MDM_API_V1_USERS_DEVELOPER_ORGANIZATIONS("app/sys/mdm/api/v1/users/developerOrganizations/"),
    MDM_API_V1_USERS_USER_GROUPS_LOGIN("app/sys/mdm/api/v1/users/userGroups/"),
    MDM_API_V1_USERS_USER_ORG_LOGIN("app/sys/mdm/api/v1/users/userOrg/"),
    MDM_API_V1_USERS_USER_ORGANIZATIONS("app/sys/mdm/api/v1/users/userOrganizations/"),
    MDM_API_V1_TIME_TABLE("app/sys/mdm/api/v1/timetable/"),
    MDM_CACHE_NAMES("app/sys/mdm/cache/names/"),
    MDM_LOG_DOC_ID_DOC_TYPE_SORT("app/sys/mdm/log/"),
    MDM_API_V1_ACCESS_REQUEST("app/sys/mdm/api/v1/accessRequests/"),
    MDM_API_V1_NSI("app/sys/mdm/api/v1/nsi/solr-code-gen/"),
    MDM_API_V2_DICTIONARY_DTO("app/sys/mdm/api/v2/dictionary/dto/"),
    MDM_API_V1_USERS_USER_GROUPS("app/sys/mdm/api/v1/users/userGroups/map"),
    MDM_API_V1_NSI_DICT_META_EXISTS("app/sys/mdm/api/v1/nsi/dict/meta/exists"),
    MDM_API_V1_NSI_DICT("app/sys/mdm/api/v1/nsi/dict/"),
    MDM_API_V1_BUSINESS_CALENDAR_WORK_OR_CALENDAR("app/sys/mdm/api/v1/businessCalendar/workOrCalendarDateEnd/");

    private final String url;

    MdmEndpoint(String url) {
        this.url = url;
    }

}
