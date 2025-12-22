package models.cdp.bus;

import lombok.Getter;
import utils.RandomUtils;

import static utils.RandomUtils.randomDigits;


@Getter
public class NotificationData {
    private final String name;
    private final String id;
    private final String code;
    private final String link;
    private final String groups;
    private final String users;
    private final String codes;
    private final String address;
    private final String status;


    public NotificationData() {
        this.name = "ОАТИ";
        this.id = RandomUtils.randomDigits(32);
        this.code = "UGD_NotificationOATI_newStatus";
        this.link = "/ugd/oati/#/app/oati/notification/view/2a8fd173-1bff-4ed7-94b2-7b8523a5ee0f";
        this.groups = null;
        this.users = "test_regression";
        this.codes = "UGD_OATI";
        this.address = "http://nginx.cdp.local:8085/app/ugd/oati";
        this.status = "1010";
    }
}
