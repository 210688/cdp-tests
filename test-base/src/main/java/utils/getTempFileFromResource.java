//package utils;
//
//import api.steps.cdp.catalogs.CatalogSteps;
//
//import java.io.File;
//import java.io.FileNotFoundException;
//import java.io.IOException;
//import java.io.InputStream;
//import java.nio.file.Files;
//import java.nio.file.StandardCopyOption;
//
//public class getTempFileFromResource {
//    public static File getTempFileFromResource(String resourcePath) throws IOException {
//        InputStream inputStream = CatalogSteps.class.getClassLoader().getResourceAsStream(resourcePath);
//        if (inputStream == null) {
//            throw new FileNotFoundException("Файл не найден в ресурсах: " + resourcePath);
//        }
//        File tempFile = File.createTempFile("temp_resource_", ".tmp");
//        tempFile.deleteOnExit();
//        Files.copy(inputStream, tempFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
//        return tempFile;
//    }
//}