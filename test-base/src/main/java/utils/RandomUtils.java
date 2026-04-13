package utils;

import org.apache.commons.lang3.StringUtils;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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
import static java.time.format.DateTimeFormatter.ofPattern;
import static java.util.UUID.randomUUID;
import static java.util.concurrent.ThreadLocalRandom.current;
import static java.util.regex.Pattern.compile;

public class RandomUtils {

    private static final Logger logger = LoggerFactory.getLogger(RandomUtils.class);
    private static final Random RANDOM = new Random();
    private static final Pattern FILE_NAME_REGEX = compile("^[^<>:\"/|?*]+$");
    private static final char[] RUSSIAN_LETTERS = "абвгдеёжзийклмнопрстуфхцчшщъыьэюя" .toCharArray();
    private static final char[] ENGLISH_LETTERS = "abcdefghijklmnopqrstuvwxyz" .toCharArray();
    private static final char[] SPECIAL_CHARS = "!@#$%^&*()_-+=[]{}|;:,.<>?/" .toCharArray();
    private static final String ALPHANUMERIC_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final String ALPHA_CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final String SPECIAL_SYMBOLS = "!@#$%^&*№?";
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = ofPattern("yyyyMMdd_HHmmss");

    public static String generateEnglishStringMixed(int length) {
        if (length <= 0) return "";

        char[] result = new char[length];
        for (int i = 0; i < length; i++) {
            char letter = ENGLISH_LETTERS[RANDOM.nextInt(ENGLISH_LETTERS.length)];
            result[i] = RANDOM.nextBoolean() ? Character.toUpperCase(letter) : letter;
        }
        return new String(result);
    }

    public static String getRandomString(int length) {
        String SALTCHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
        StringBuilder result = new StringBuilder();
        while (result.length() < length) {
            int index = (int) (RANDOM.nextFloat() * SALTCHARS.length());
            result.append(SALTCHARS.charAt(index));
        }

        return result.toString();
    }

    public static String getRandomSpecSymbol(int length) {
        StringBuilder result = new StringBuilder();
        while (result.length() < length) {
            int index = RANDOM.nextInt(SPECIAL_SYMBOLS.length());
            result.append(SPECIAL_SYMBOLS.charAt(index));
        }
        return result.toString();
    }

    public static String getRandomLatinsCharacters(int length) {
        StringBuilder result = new StringBuilder();
        while (result.length() < length) {
            int index = RANDOM.nextInt(ALPHA_CHARACTERS.length());
            result.append(ALPHA_CHARACTERS.charAt(index));
        }
        return result.toString();
    }

    /**
     * Возвращаем строку из N цифр, например "047193"
     */
    public static String randomDigits(int length) {
        if (length <= 0) {
            throw new IllegalArgumentException("длина должна быть > 0");
        }

        StringBuilder sb = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            sb.append(ThreadLocalRandom.current().nextInt(10));
        }
        return sb.toString();
    }


    public static String generateRandomString(int length) {
        char[] chars = ALPHANUMERIC_CHARACTERS.toCharArray();
        SecureRandom random = new SecureRandom();
        StringBuilder stringBuilder = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            int randomIndex = random.nextInt(chars.length);
            stringBuilder.append(chars[randomIndex]);
        }

        return stringBuilder.append("_autotest").toString();
    }


    public static String getRandomMessage(int min, int max) {
        String[] words = {"and", "or", "but", "because",
                "red", "white", "Jane", "John", "Bobby",
                "man", "woman", "fish", "elephant", "unicorn",
                "a", "the", "every", "some", "any", "all",
                "big", "tiny", "pretty", "bald", "small",
                "runs", "jumps", "talks", "sleeps", "walks",
                "loves", "hates", "sees", "knows", "looks for", "finds",
                ", ", ", ", ", ", ". ", ". "};

        StringBuilder message = new StringBuilder();
        int messageLength = randomDigits(min, max);
        while (message.length() < messageLength) {
            int wordIndex = randomDigits(0, words.length - 1);
            message.append(words[wordIndex]).append(" ");
        }

        String readyMessage = StringUtils.capitalize(message.toString())
                .replace("  ", " ")
                .replace(" ,", ",")
                .replace(" .", ".").trim();

        logger.info("Generated message: " + readyMessage);

        return readyMessage;
    }

    public static int randomDigits(int min, int max) {
        return RANDOM.nextInt((max - min) + 1) + min;
    }

    public static String randomUUIDGenerator() {
        UUID randomUUID = randomUUID();
        return randomUUID.toString();
    }

    public static String getRandomStringText(int length) {
        String DEFAULT_CHARSET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder result = new StringBuilder(length);
        int saltCharsLength = DEFAULT_CHARSET.length();

        for (int i = 0; i < length; i++) {
            int index = current().nextInt(saltCharsLength);
            result.append(DEFAULT_CHARSET.charAt(index));
        }
        return result.append("_FromAutotest").toString();
    }

    public static String getRandomStringTextUi(int length) {
        String DEFAULT_CHARSET = "abcdefghijklmnopqrstuvwxyz";
        StringBuilder result = new StringBuilder(length);
        int saltCharsLength = DEFAULT_CHARSET.length();

        for (int i = 0; i < length; i++) {
            int index = current().nextInt(saltCharsLength);
            result.append(DEFAULT_CHARSET.charAt(index));
        }
        return result.append("_autotest").toString();
    }

    private static final Map<String, List<String>> WORDS_BY_GENDER = Map.of(
            "feminine", List.of("книга", "кошка", "гитара", "картина"),
            "men", List.of("стол", "мужчина", "компьютер", "телефон"),
            "average", List.of("окно", "поле", "яблоко", "письмо"),
            "multiple", List.of("ножницы", "очки", "часы", "брюки")
    );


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

    public static File createNewRandomFile(String directoryPath, String fileName, int expectedFileSize, String fileExtension) {

        if (!FILE_NAME_REGEX.matcher(fileName).matches()) {
            throw new IllegalArgumentException("В имени файла содержатся недопустимые символы, создание файла невозможно: " + fileName);
        }

        // Проверить размер файла
        if (expectedFileSize <= 0) {
            throw new IllegalArgumentException("Файл должен иметь размер больше 0: " + expectedFileSize);
        }

        // Проверить существование директории если её нет то создаем
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            try {
                Files.createDirectories(directory.toPath());
                logger.info("Директория создана");
            } catch (IOException e) {
                throw new IllegalStateException("Не удалось создать директорию: " + directoryPath);
            }
        } else if (!directory.isDirectory()) {
            throw new IllegalArgumentException("Путь не является директорией: " + directoryPath);
        }

        // Проверить расширение файла, если нет точки, то добавляем её
        if (!fileExtension.startsWith(".")) {
            fileExtension = "." + fileExtension;
        }

        // Полный  путь до файла
        Path filePath = Paths.get(directoryPath, fileName + fileExtension);
        File file = filePath.toFile();

        try {
            if (file.createNewFile()) {
                logger.info("Файл успешно создан: {}", filePath);
                // Запись случайных данных файл
                RandomDataWriteToFile(file, expectedFileSize);
            } else {
                logger.error("Не удалось создать файл: {}", filePath);
            }
        } catch (IOException e) {
            logger.error("Произошла ошибка при создании файла: {}", filePath, e);
        }

        return file;
    }

    private static void RandomDataWriteToFile(File file, int fileSizeInBytes) throws IOException {
        byte[] data = new byte[fileSizeInBytes];
        new SecureRandom().nextBytes(data);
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

    public static File createTextFileWithContent(String directoryPath, String fileName, String content, String fileExtension) {
        if (!FILE_NAME_REGEX.matcher(fileName).matches()) {
            throw new IllegalArgumentException("В имени файла содержатся недопустимые символы, создание файла невозможно: " + fileName);
        }

        if (content == null || content.isEmpty()) {
            throw new IllegalArgumentException("Текст для записи в файл не должен быть пустым");
        }

        // Создание директории, если её нет
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            try {
                Files.createDirectories(directory.toPath());
                logger.info("Директория создана: {}", directoryPath);
            } catch (IOException e) {
                throw new IllegalStateException("Не удалось создать директорию: " + directoryPath, e);
            }
        } else if (!directory.isDirectory()) {
            throw new IllegalArgumentException("Указанный путь не является директорией: " + directoryPath);
        }

        //Проверяем расширение файла
        if (!fileExtension.startsWith(".")) {
            fileExtension = "." + fileExtension;
        }

        //Полный путь до файла
        Path filePath = Paths.get(directoryPath, fileName + fileExtension);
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

    public static File createPdfFileWithText(String directoryPath, String fileName, String text, String fileExtension) {
        validatePdfExtension(fileExtension);
        validateFileName(fileName);

        Path dir = Path.of(directoryPath);
        createDirectory(dir);

        String normalizedExtension = normalizePdfExtension(fileExtension);
        Path filePath = dir.resolve(fileName + normalizedExtension);

        createPdf(filePath, text);
        return filePath.toFile();
    }

    public static Path createTestPdf(Path dir, String fileName, String text) {
        String normalizedFileName = fileName.endsWith(".pdf") ? fileName : fileName + ".pdf";
        Path filePath = dir.resolve(normalizedFileName);

        createPdf(filePath, text);
        return filePath;
    }

    private static void createPdf(Path filePath, String text) {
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

            document.save(filePath.toFile());
            logger.info("PDF файл успешно создан: {}", filePath);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при создании PDF файла: " + filePath, e);
        }
    }

    private static void validatePdfExtension(String fileExtension) {
        if (fileExtension == null ||
                !(fileExtension.equalsIgnoreCase("pdf") || fileExtension.equalsIgnoreCase(".pdf"))) {
            throw new IllegalArgumentException("Расширение файла должно быть PDF (.pdf)");
        }
    }

    private static String normalizePdfExtension(String fileExtension) {
        return fileExtension.startsWith(".") ? fileExtension : "." + fileExtension;
    }

    private static void validateFileName(String fileName) {
        if (!FILE_NAME_REGEX.matcher(fileName).matches()) {
            throw new IllegalArgumentException("Недопустимые символы в имени файла: " + fileName);
        }
    }

    private static void createDirectory(Path dir) {
        if (Files.exists(dir)) {
            if (!Files.isDirectory(dir)) {
                throw new IllegalArgumentException("Путь не является директорией: " + dir);
            }
            return;
        }

        try {
            Files.createDirectories(dir);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось создать директорию: " + dir, e);
        }
    }
}

