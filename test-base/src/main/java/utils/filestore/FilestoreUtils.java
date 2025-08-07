package utils.filestore;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import models.cdp.filestore.FileFolderData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

import static api.steps.cdp.reporter.ReporterSteps.*;

public class FilestoreUtils {
    private static final Logger logger = LoggerFactory.getLogger(FilestoreUtils.class);

    public static void printAllFiles(Response response) {
        String jsonString = response.getBody().asString();
        ObjectMapper mapper = new ObjectMapper();
        try {
            JsonNode root = mapper.readTree(jsonString);
            JsonNode files = root.get("files");

            if (files != null && files.isArray()) {
                for (JsonNode file : files) {
                    String name = file.get("name").asText("");
                    if (name.startsWith("autotest_")) {
                        String rawId = file.get("id").asText("");
                        int sepIndex = rawId.indexOf(';');
                        String trimmedId = (sepIndex != -1) ? rawId.substring(0, sepIndex) : rawId;
                        System.out.println(trimmedId);

                    }
                }
            } else {
                logger.warn("Массив 'files' не найден или не является массивом.");
            }
        } catch (Exception e) {
            logger.error("Ошибка при обработке JSON-ответа", e);
        }
    }

    public static void deleteAllFilesFromFolder(FileFolderData folder, int expectedHttpStatusCode) {
        Response response = getFolderContentResponse(folder.getFolderId(), expectedHttpStatusCode);
        List<String> versionSeriesIds = extractVersionSeriesIds(response);
        if (!versionSeriesIds.isEmpty()) {
            deleteFilesByIds(versionSeriesIds, 204);
        }
    }
}
