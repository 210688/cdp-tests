package data.endpoints;

import lombok.Getter;

@Getter
public enum SearchEndpoint {
    SEARCH_SOLR_ADMIN_LAST_UPDATE_DATA("app/sys/search/v1/solr/admin/lastUpdateDate"),
    GENERAL_SEARCH_IN_SOLR("app/sys/search/v1/solr/common"),
    QUERY_SEARCH_IN_SOLR("app/sys/search/v1/solr/query"),
    SEARCH_V1_SOLR_BY_IDS("app/sys/search/v1/solr/byIds");

    private final String path;

    SearchEndpoint(String path) {
        this.path = path;
    }
}
