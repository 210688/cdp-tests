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
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

import static java.lang.String.format;
import static java.time.LocalDateTime.now;
import static java.time.format.DateTimeFormatter.ofPattern;
import static java.util.UUID.randomUUID;
import static java.util.concurrent.ThreadLocalRandom.current;
import static java.util.regex.Pattern.compile;

public class RandomUtils {

    private static final Logger logger = LoggerFactory.getLogger(RandomUtils.class);

    private static final Random RANDOM = new Random();
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Pattern FILE_NAME_REGEX = compile("^[^<>:\"/|?*]+$");
    private static final char[] RUSSIAN_LETTERS = "абвгдеёжзийклмнопрстуфхцчшщъыьэюя".toCharArray();
    private static final char[] ENGLISH_LETTERS = "abcdefghijklmnopqrstuvwxyz".toCharArray();
    private static final char[] SPECIAL_CHARS = "!@#$%^&*()_-+=[]{}|;:,.<>?/".toCharArray();
    private static final String ALPHANUMERIC_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final String ALPHA_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final String SPECIAL_SYMBOLS = "!@#$%^&*№?";
    private static final String DEFAULT_CHARSET = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE_AND_DIGITS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";

    private static final String AUTOTEST_SUFFIX = "auto_";

    private static final DateTimeFormatter TIMESTAMP_FORMATTER =
            ofPattern("yyyyMMdd_HHmmss");

    private static final Map<String, List<String>> WORDS_BY_GENDER = Map.of(
            "feminine", List.of("книга", "кошка", "гитара", "картина"),
            "men", List.of("стол", "мужчина", "компьютер", "телефон"),
            "average", List.of("окно", "поле", "яблоко", "письмо"),
            "multiple", List.of("ножницы", "очки", "часы", "брюки")
    );

    private RandomUtils() {
    }

    public static String generateEnglishStringMixed(int length) {
        if (length <= 0) {
            return "";
        }

        char[] result = new char[length];
        for (int i = 0; i < length; i++) {
            char letter = ENGLISH_LETTERS[RANDOM.nextInt(ENGLISH_LETTERS.length)];
            result[i] = RANDOM.nextBoolean() ? Character.toUpperCase(letter) : letter;
        }
        return new String(result);
    }

    public static String getRandomString(int length) {
        validatePositiveLength(length);
        return randomFromCharset(UPPERCASE_AND_DIGITS, length);
    }

    public static String getRandomSpecSymbol(int length) {
        validatePositiveLength(length);
        return randomFromCharset(SPECIAL_SYMBOLS, length);
    }

    public static String getRandomLatinsCharacters(int length) {
        validatePositiveLength(length);
        return randomFromCharset(ALPHA_CHARACTERS, length);
    }

    /**
     * Возвращаем строку из N цифр, например "047193"
     */
    public static String randomDigits(int length) {
        validatePositiveLength(length);

        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(current().nextInt(10));
        }
        return sb.toString();
    }

    public static String generateRandomString(int length) {
        validatePositiveLength(length);
        return randomFromCharset(ALPHANUMERIC_CHARACTERS, length, SECURE_RANDOM) + "_autotest";
    }

    public static String getRandomMessage(int min, int max) {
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

        int messageLength = randomDigits(min, max);
        StringBuilder message = new StringBuilder(messageLength);

        while (message.length() < messageLength) {
            int wordIndex = randomDigits(0, words.length - 1);
            message.append(words[wordIndex]).append(" ");
        }

        String readyMessage = StringUtils.capitalize(message.toString())
                .replace("  ", " ")
                .replace(" ,", ",")
                .replace(" .", ".")
                .trim();

        logger.info("Generated message: {}", readyMessage);
        return readyMessage;
    }

    public static int randomDigits(int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException("min не может быть больше max");
        }
        return RANDOM.nextInt((max - min) + 1) + min;
    }

    public static String randomUUIDGenerator() {
        return randomUUID().toString();
    }

    public static String getRandomStringText(int length) {
        validatePositiveLength(length);

        return randomFromCharset(DEFAULT_CHARSET, length);
    }

    public static String getRandomMenWord() {
        return getRandomWordByGender("men");
    }

    public static String getRandomWordByGender(String gender) {
        List<String> words = WORDS_BY_GENDER.get(gender.toLowerCase());
        if (words == null || words.isEmpty()) {
            throw new IllegalArgumentException("Неизвестный пол: " + gender);
        }
        return words.get(RANDOM.nextInt(words.size()));
    }

    public static File createNewRandomFile(
            String directoryPath,
            String fileName,
            int expectedFileSize,
            String fileExtension
    ) {
        if (expectedFileSize <= 0) {
            throw new IllegalArgumentException("Файл должен иметь размер больше 0: " + expectedFileSize);
        }

        Path filePath = prepareFilePath(directoryPath, fileName, fileExtension);
        File file = filePath.toFile();

        try {
            if (file.createNewFile()) {
                logger.info("Файл успешно создан: {}", filePath);
                RandomDataWriteToFile(file, expectedFileSize);
            } else {
                logger.warn("Файл уже существует: {}", filePath);
            }
        } catch (IOException e) {
            throw new RuntimeException("Не удалось создать файл: " + filePath, e);
        }

        return file;
    }

    private static void RandomDataWriteToFile(File file, int fileSizeInBytes) throws IOException {
        byte[] data = new byte[fileSizeInBytes];
        SECURE_RANDOM.nextBytes(data);
        Files.write(file.toPath(), data);
    }

    public static String generateUniqueFileNameForAutotest() {
        String timestamp = now().format(TIMESTAMP_FORMATTER);
        String uuidPart = randomUUID().toString().substring(0, 4);
        return format("autotest_%s_%s", uuidPart, timestamp);
    }

    public static File createUploadFile(String extension) throws IOException {
        Path dir = Paths.get("build/uploads");
        Files.createDirectories(dir);
        return Files.createTempFile(dir, "autotest_", extension).toFile();
    }

    public static File createTextFileWithContent(
            String directoryPath,
            String fileName,
            String content,
            String fileExtension
    ) {
        if (content == null || content.isEmpty()) {
            throw new IllegalArgumentException("Текст для записи в файл не должен быть пустым");
        }

        Path filePath = prepareFilePath(directoryPath, fileName, fileExtension);
        File file = filePath.toFile();

        try {
            if (file.createNewFile()) {
                logger.info("Файл успешно создан: {}", filePath);
                Files.writeString(filePath, content, StandardCharsets.UTF_8);
                logger.info("В файл записано {} байт", content.getBytes(StandardCharsets.UTF_8).length);
            } else {
                logger.warn("Файл уже существует: {}", filePath);
            }
        } catch (IOException e) {
            logger.error("Ошибка при создании или записи файла: {}", filePath, e);
            throw new RuntimeException("Не удалось создать файл: " + filePath, e);
        }

        return file;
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
        if (fileExtension == null ||
                !(fileExtension.equalsIgnoreCase("pdf") || fileExtension.equalsIgnoreCase(".pdf"))) {
            throw new IllegalArgumentException("Расширение файла должно быть PDF (.pdf)");
        }

        Path filePath = prepareFilePath(directoryPath, fileName, fileExtension);
        File file = filePath.toFile();

        System.setProperty("pdfbox.fontcache", "false");

        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);

            try (InputStream fontStream = Thread.currentThread()
                    .getContextClassLoader()
                    .getResourceAsStream("filesForTests/fonts/arial.ttf")) {

                if (fontStream == null) {
                    throw new IllegalStateException(
                            "Не найден файл шрифта arial.ttf в ресурсах /filesForTests/fonts/"
                    );
                }

                PDType0Font font = PDType0Font.load(document, fontStream);

                try (PDPageContentStream contentStream = new PDPageContentStream(document, page)) {
                    contentStream.beginText();
                    contentStream.setFont(font, 12);
                    contentStream.newLineAtOffset(50, 700);
                    contentStream.showText(text);
                    contentStream.endText();
                }
            }

            document.save(file);
            logger.info("PDF файл успешно создан: {}", filePath);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при создании PDF файла: " + filePath, e);
        }

        return file;
    }

    private static String randomFromCharset(String charset, int length) {
        return randomFromCharset(charset, length, RANDOM);
    }


    private static String randomFromCharset(String charset, int length, Random random) {
        validatePositiveLength(length);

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

    private static Path prepareFilePath(String directoryPath, String fileName, String fileExtension) {
        validateFileName(fileName);
        ensureDirectoryExists(directoryPath);
        String normalizedExtension = normalizeExtension(fileExtension);
        return Paths.get(directoryPath, fileName + normalizedExtension);
    }

    private static void validateFileName(String fileName) {
        if (!FILE_NAME_REGEX.matcher(fileName).matches()) {
            throw new IllegalArgumentException(
                    "В имени файла содержатся недопустимые символы, создание файла невозможно: " + fileName
            );
        }
    }

    private static void ensureDirectoryExists(String directoryPath) {
        File directory = new File(directoryPath);

        if (!directory.exists()) {
            try {
                Files.createDirectories(directory.toPath());
                logger.info("Директория создана: {}", directoryPath);
            } catch (IOException e) {
                throw new IllegalStateException("Не удалось создать директорию: " + directoryPath, e);
            }
        } else if (!directory.isDirectory()) {
            throw new IllegalArgumentException("Путь не является директорией: " + directoryPath);
        }
    }

    private static String normalizeExtension(String fileExtension) {
        if (fileExtension == null || fileExtension.isBlank()) {
            throw new IllegalArgumentException("Расширение файла не должно быть пустым");
        }
        return fileExtension.startsWith(".") ? fileExtension : "." + fileExtension;
    }

    public static String generateRandomLogin(int length) {
        StringBuilder stringBuilder = new StringBuilder(AUTOTEST_SUFFIX);

        for (int i = 0; i < length; i++) {
            stringBuilder.append(DEFAULT_CHARSET.charAt(
                    ThreadLocalRandom.current().nextInt(DEFAULT_CHARSET.length())
            ));
        }
        return stringBuilder.toString();
    }
}
