package helpers.filter;

import io.qameta.allure.Allure;
import io.qameta.allure.attachment.DefaultAttachmentProcessor;
import io.qameta.allure.attachment.FreemarkerAttachmentRenderer;

public class AttachmentsHelper {
    public static void attachByType(String attachName, AttachmentType attachType, String attachData) {
        Allure.addAttachment(attachName, attachType.value(), attachData);
    }

    public static void attachSql(final String sql) {
        final SqlAttachment sqlAttachment = new SqlAttachment("SQL query", sql);
        new DefaultAttachmentProcessor().addAttachment(
                sqlAttachment,
                new FreemarkerAttachmentRenderer("sql-query.ftl")
        );
    }
}

