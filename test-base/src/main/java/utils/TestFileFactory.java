package utils;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

public final class TestFileFactory {

    private static final Pattern FILE_NAME_REGEX = Pattern.compile("^[a-zA-Z0-9._-]+$");
    private static final String PDF_FONT_RESOURCE = "filesForTests/fonts/arial.ttf";

    private TestFileFactory() {
    }

    public static Path pdf(Path dir, String fileName, String text) {
        Path filePath = dir.resolve(withExtension(fileName, ".pdf"));
        validateFileName(filePath.getFileName().toString());
        createPdf(filePath, text);
        return filePath;
    }

    public static Path txt(Path dir, String fileName, String text) {
        Path filePath = dir.resolve(withExtension(fileName, ".txt"));
        validateFileName(filePath.getFileName().toString());

        try {
            Files.writeString(filePath, text, StandardCharsets.UTF_8);
            return filePath;
        } catch (IOException e) {
            throw new UncheckedIOException("Ошибка при создании TXT файла: " + filePath, e);
        }
    }

    public static Path jpg(Path dir, String fileName, int width, int height, String text) {
        Path filePath = dir.resolve(withExtension(fileName, ".jpg"));
        validateFileName(filePath.getFileName().toString());
        createJpg(filePath, width, height, text);
        return filePath;
    }

    public static Path jpg(Path dir, String fileName) {
        return jpg(dir, fileName, 400, 200, "Test JPG");
    }

    public static Path xml(Path dir, String fileName, String content) {
        Path filePath = dir.resolve(withExtension(fileName, ".xml"));
        validateFileName(filePath.getFileName().toString());

        try {
            Files.writeString(filePath, content, StandardCharsets.UTF_8);
            return filePath;
        } catch (IOException e) {
            throw new UncheckedIOException("Ошибка при создании XML файла: " + filePath, e);
        }
    }

    private static void createPdf(Path filePath, String text) {
        System.setProperty("pdfbox.fontcache", "false");

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (InputStream fontStream = Thread.currentThread()
                    .getContextClassLoader()
                    .getResourceAsStream(PDF_FONT_RESOURCE)) {

                if (fontStream == null) {
                    throw new IllegalStateException(
                            "Не найден файл шрифта в resources/" + PDF_FONT_RESOURCE
                    );
                }

                PDType0Font font = PDType0Font.load(document, fontStream);

                try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                    contentStream.beginText();
                    contentStream.setFont(font, 12);
                    contentStream.newLineAtOffset(50, 700);
                    contentStream.showText(text == null ? "" : text);
                    contentStream.endText();
                }
            }

            document.save(filePath.toFile());
        } catch (IOException e) {
            throw new UncheckedIOException("Ошибка при создании PDF файла: " + filePath, e);
        }
    }

    private static void createJpg(Path filePath, int width, int height, String text) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Ширина и высота должны быть больше 0");
        }

        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();

        try {
            graphics.setColor(Color.WHITE);
            graphics.fillRect(0, 0, width, height);

            graphics.setColor(Color.BLACK);
            graphics.setFont(new Font("Arial", Font.PLAIN, 18));
            graphics.drawString(text == null ? "" : text, 20, Math.min(height / 2, 100));
        } finally {
            graphics.dispose();
        }

        try {
            ImageIO.write(image, "jpg", filePath.toFile());
        } catch (IOException e) {
            throw new UncheckedIOException("Ошибка при создании JPG файла: " + filePath, e);
        }
    }

    private static String withExtension(String fileName, String extension) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("Имя файла не должно быть пустым");
        }

        return fileName.endsWith(extension) ? fileName : fileName + extension;
    }

    private static void validateFileName(String fileName) {
        if (!FILE_NAME_REGEX.matcher(fileName).matches()) {
            throw new IllegalArgumentException("Недопустимые символы в имени файла: " + fileName);
        }
    }
}