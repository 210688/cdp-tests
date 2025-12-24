package data.endpoints;

import lombok.Getter;

@Getter
public enum SearchEndpoint {
    SEARCH_SOLR_ADMIN_LAST_UPDATE_DATA("app/sys/search/v1/solr/admin/lastUpdateDate"),
    GENERAL_SEARCH_IN_SOLR("app/sys/search/v1/solr/common"),
    QUERY_SEARCH_IN_SOLR("app/sys/search/v1/solr/query"),
    SEARCH_CORES_TYPE_ENDPOINT("app/sys/search/v1/solr/admin/coresAndTypes"),
    SEARCH_V1_SOLR_BY_IDS("app/sys/search/v1/solr/byIds"),
    SEARCH_V1_SOLR_ADMIN_ERRORS("app/sys/search/v1/solr/admin/errors"),
    SEARCH_V1_SOLR_ADMIN_WARNINGS("app/sys/search/v1/solr/admin/warnings"),
    SEARCH_V1_SOLR_ADMIN_EXPORT_DICTIONARIES("app/sys/search/v1/solr/admin/exportDictionaries"),
    SEARCH_V1_REPORT("app/sys/search/v1/report/searchSettings/"),
    SEARCH_V1_SOLR_COMMON("app/sys/search/v1/solr/common");

    private final String url;

    SearchEndpoint(String url) {
        this.url = url;
    }
}
