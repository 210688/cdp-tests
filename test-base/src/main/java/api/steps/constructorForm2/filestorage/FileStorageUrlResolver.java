package api.steps.constructorForm2.filestorage;

import static data.endpoints.ConstructorFormEndpoint.ADD_FILE_WITH_ID;
import static data.endpoints.ConstructorFormEndpoint.LOAD_FILE_IN_STORAGE_TYPE_ENDPOINT;
import static utils.constructorFormUtils.UrlUtils.joinUrl;

public class FileStorageUrlResolver {

    public static String resolve(FileStorageRequest request) {

        String baseUrl = request.fileId() != null
                ? ADD_FILE_WITH_ID.getUrlWithParams(
                request.storageType(),
                request.fileId()
        )
                : LOAD_FILE_IN_STORAGE_TYPE_ENDPOINT.getUrlWithParams(
                request.storageType()
        );

        if (request.fileName() == null) {
            return baseUrl;
        }

        return joinUrl(baseUrl, request.fileName());
    }
}