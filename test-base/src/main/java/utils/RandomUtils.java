package utils;

import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.SecureRandom;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

import static java.lang.String.format;
import static java.time.LocalDateTime.now;

public final class RandomUtils {

    private static final Logger logger = LoggerFactory.getLogger(RandomUtils.class);

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final Pattern FILE_NAME_REGEX = Pattern.compile("^[^<>:\"/|?*]+$");

    private static final String DEFAULT_CHARSET = "abcdefghijklmnopqrstuvwxyz";
    private static final String ALPHA_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE_AND_DIGITS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
    private static final String SPECIAL_SYMBOLS = "!@#$%^&*№?";

    private static final String AUTOTEST_PREFIX = "auto_";
    private static final String PDF_FONT_PATH = "filesForTests/fonts/arial.ttf";

    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

    private static final Map<WordGender, List<String>> WORDS_BY_GENDER = Map.of(
            WordGender.FEMININE, List.of("книга", "кошка", "гитара", "картина"),
            WordGender.MASCULINE, List.of("стол", "мужчина", "компьютер", "телефон"),
            WordGender.NEUTER, List.of("окно", "поле", "яблоко", "письмо"),
            WordGender.PLURAL, List.of("ножницы", "очки", "часы", "брюки")
    );

    private RandomUtils() {
    }

    public enum WordGender {
        FEMININE,
        MASCULINE,
        NEUTER,
        PLURAL
    }

    public static String generateEnglishStringMixed(int length) {
        validatePositiveLength(length);

        StringBuilder result = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            char letter = DEFAULT_CHARSET.charAt(
                    randomInt(0, DEFAULT_CHARSET.length() - 1)
            );

            result.append(
                    ThreadLocalRandom.current().nextBoolean()
                            ? Character.toUpperCase(letter)
                            : letter
            );
        }

        return result.toString();
    }

    public static String getRandomString(int length) {
        return randomFromCharset(UPPERCASE_AND_DIGITS, length);
    }

    public static String getRandomSpecSymbol(int length) {
        return randomFromCharset(SPECIAL_SYMBOLS, length);
    }

    public static String getRandomLatinsCharacters(int length) {
        return randomFromCharset(ALPHA_CHARACTERS, length);
    }

    public static String randomDigits(int length) {
        validatePositiveLength(length);

        StringBuilder result = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            result.append(randomInt(0, 9));
        }

        return result.toString();
    }

    public static String getRandomMessage(int minLength, int maxLength) {
        int targetLength = randomInt(minLength, maxLength);

        String[] words = {
                "and", "or", "but", "because",
                "red", "white", "Jane", "John", "Bobby",
                "man", "woman", "fish", "elephant", "unicorn",
                "a", "the", "every", "some", "any", "all",
                "big", "tiny", "pretty", "bald", "small",
                "runs", "jumps", "talks", "sleeps", "walks",
                "loves", "hates", "sees", "knows", "looks for", "finds",
                ", ", ", ", ", ", ". ", ". "
        };

        StringBuilder message = new StringBuilder(targetLength);

        while (message.length() < targetLength) {
            message.append(words[randomInt(0, words.length - 1)]).append(" ");
        }

        String readyMessage = StringUtils.capitalize(message.toString())
                .replace("  ", " ")
                .replace(" ,", ",")
                .replace(" .", ".")
                .trim();

        logger.info("Generated message: {}", readyMessage);
        return readyMessage;
    }

    public static int randomInt(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("min не может быть больше max");
        }

        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    public static String randomUUIDGenerator() {
        return UUID.randomUUID().toString();
    }

    public static String getRandomStringText(int length) {
        return randomFromCharset(DEFAULT_CHARSET, length);
    }

    public static String getRandomMenWord() {
        return getRandomWordByGender(WordGender.MASCULINE);
    }

    public static String getRandomWordByGender(WordGender gender) {
        List<String> words = WORDS_BY_GENDER.get(gender);

        if (words == null || words.isEmpty()) {
            throw new IllegalArgumentException("Неизвестный род слова: " + gender);
        }

        return words.get(randomInt(0, words.size() - 1));
    }

    public static File createRandomFileWithExtension(
            String directoryPath,
            String fileName,
            int fileSizeInBytes,
            String fileExtension
    ) {
        if (fileSizeInBytes <= 0) {
            throw new IllegalArgumentException("Размер файла должен быть больше 0: " + fileSizeInBytes);
        }

        Path filePath = prepareFilePath(directoryPath, fileName, fileExtension);

        try {
            Files.deleteIfExists(filePath);
            Files.createFile(filePath);
            writeRandomDataToFile(filePath, fileSizeInBytes);

            logger.info("Создан файл: {}", filePath);
            return filePath.toFile();
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать файл: " + filePath, e);
        }
    }

    public static String generateUniqueFileNameForAutotest() {
        String timestamp = now().format(TIMESTAMP_FORMATTER);
        String uuidPart = UUID.randomUUID().toString().substring(0, 4);

        return format("autotest_%s_%s", uuidPart, timestamp);
    }

    public static File createTextFileWithContent(
            String directoryPath,
            String fileName,
            String content,
            String fileExtension
    ) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Текст для записи в файл не должен быть пустым");
        }

        Path filePath = prepareFilePath(directoryPath, fileName, fileExtension);

        try {
            Files.writeString(
                    filePath,
                    content,
                    StandardCharsets.UTF_8
            );

            logger.info("Файл успешно создан или перезаписан: {}", filePath);
            return filePath.toFile();
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать файл: " + filePath, e);
        }
    }

    public static File createDocxFileWithContent(
            String directoryPath,
            String fileName,
            String content
    ) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException(
                    "Текст для записи в DOCX не должен быть пустым"
            );
        }

        Path filePath = prepareFilePath(
                directoryPath,
                fileName,
                "docx"
        );

        try {
            Files.createDirectories(filePath.getParent());

            try (XWPFDocument document = new XWPFDocument();
                 OutputStream outputStream = Files.newOutputStream(
                         filePath,
                         StandardOpenOption.CREATE,
                         StandardOpenOption.TRUNCATE_EXISTING
                 )) {

                XWPFParagraph paragraph = document.createParagraph();
                XWPFRun run = paragraph.createRun();
                run.setText(content);

                document.write(outputStream);
            }

            logger.info("DOCX файл успешно создан: {}", filePath);

            return filePath.toFile();

        } catch (IOException e) {
            logger.error("Ошибка при создании DOCX файла: {}", filePath, e);

            throw new RuntimeException(
                    "Не удалось создать DOCX файл: " + filePath,
                    e
            );
        }
    }

    public static File createPdfFileWithText(
            String directoryPath,
            String fileName,
            String text,
            String fileExtension
    ) {
        validatePdfExtension(fileExtension);

        Path filePath = prepareFilePath(directoryPath, fileName, fileExtension);

        System.setProperty("pdfbox.fontcache", "false");

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            PDType0Font font = loadPdfFont(document);
            writeTextToPdfPage(document, page, font, text);

            document.save(filePath.toFile());

            logger.info("PDF файл успешно создан: {}", filePath);
            return filePath.toFile();
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при создании PDF файла: " + filePath, e);
        }
    }

    public static String generateRandomLogin(int length) {
        validatePositiveLength(length);
        return AUTOTEST_PREFIX + randomFromCharset(DEFAULT_CHARSET, length);
    }

    private static void writeRandomDataToFile(Path filePath, int fileSizeInBytes) throws IOException {
        byte[] data = new byte[fileSizeInBytes];
        SECURE_RANDOM.nextBytes(data);
        Files.write(filePath, data);
    }

    private static PDType0Font loadPdfFont(PDDocument document) throws IOException {
        InputStream fontStream = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream(PDF_FONT_PATH);

        if (fontStream == null) {
            throw new IllegalStateException("Не найден файл шрифта: " + PDF_FONT_PATH);
        }

        try (fontStream) {
            return PDType0Font.load(document, fontStream);
        }
    }

    private static void writeTextToPdfPage(
            PDDocument document,
            PDPage page,
            PDType0Font font,
            String text
    ) throws IOException {
        try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
            contentStream.beginText();
            contentStream.setFont(font, 12);
            contentStream.newLineAtOffset(50, 700);
            contentStream.showText(text);
            contentStream.endText();
        }
    }

    private static String randomFromCharset(String charset, int length) {
        return randomFromCharset(charset, length, ThreadLocalRandom.current());
    }

    private static String randomFromCharset(String charset, int length, Random random) {
        validatePositiveLength(length);

        if (charset == null || charset.isEmpty()) {
            throw new IllegalArgumentException("Набор символов не должен быть пустым");
        }

        StringBuilder result = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            result.append(charset.charAt(random.nextInt(charset.length())));
        }

        return result.toString();
    }

    private static void validatePositiveLength(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("Длина должна быть больше нуля");
        }
    }

    private static void validatePdfExtension(String fileExtension) {
        if (fileExtension == null ||
                !(fileExtension.equalsIgnoreCase("pdf") || fileExtension.equalsIgnoreCase(".pdf"))) {
            throw new IllegalArgumentException("Расширение файла должно быть PDF (.pdf)");
        }
    }

    private static Path prepareFilePath(String directoryPath, String fileName, String fileExtension) {
        validateFileName(fileName);
        ensureDirectoryExists(directoryPath);

        return Paths.get(directoryPath, fileName + normalizeExtension(fileExtension));
    }

    private static void validateFileName(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("Имя файла не должно быть пустым");
        }

        if (!FILE_NAME_REGEX.matcher(fileName).matches()) {
            throw new IllegalArgumentException(
                    "В имени файла содержатся недопустимые символы: " + fileName
            );
        }
    }

    private static void ensureDirectoryExists(String directoryPath) {
        if (directoryPath == null || directoryPath.isBlank()) {
            throw new IllegalArgumentException("Путь к директории не должен быть пустым");
        }

        Path directory = Paths.get(directoryPath);

        if (Files.exists(directory) && !Files.isDirectory(directory)) {
            throw new IllegalArgumentException("Путь не является директорией: " + directoryPath);
        }

        try {
            Files.createDirectories(directory);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось создать директорию: " + directoryPath, e);
        }
    }

    private static String normalizeExtension(String fileExtension) {
        if (fileExtension == null || fileExtension.isBlank()) {
            throw new IllegalArgumentException("Расширение файла не должно быть пустым");
        }

        return fileExtension.startsWith(".") ? fileExtension : "." + fileExtension;
    }
}
