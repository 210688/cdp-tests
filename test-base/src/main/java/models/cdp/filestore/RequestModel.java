package models.cdp.filestore;

import java.util.List;

public class RequestModel {
    private List<String> ids;

    public RequestModel(List<String> ids) {
        this.ids = ids;
    }

    public List<String> getIds() {
        return ids;
    }

    public void setIds(List<String> ids) {
        this.ids = ids;
    }
}

