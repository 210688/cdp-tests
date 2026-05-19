package utils;

import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Allure;
import org.openqa.selenium.WebDriver;
import ru.yandex.qatools.ashot.AShot;
import ru.yandex.qatools.ashot.comparison.ImageDiff;
import ru.yandex.qatools.ashot.comparison.ImageDiffer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URL;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.WebDriverRunner.getWebDriver;

public class PdfComparison {

    //===========Сравнение скриншотов=========

    public static void pdfCompare(SelenideElement pdfArea, String imageName) throws IOException {

        /*pdfArea.shouldBe(visible);
        WebDriver driver = WebDriverRunner.getWebDriver();
        BufferedImage currentImage = new AShot()
                .takeScreenshot(driver, pdfArea)
                .getImage();*/

        //search
        // Проверяем, существует ли файл в classpath
        URL resourceUrl = PdfComparison.class.getClassLoader()
                .getResource("filesForTests/cdp2/screenshots/" + imageName + ".png");

        if (resourceUrl == null) {
            System.err.println("Файл не найден в classpath: " + imageName);
            // Перечислим все файлы в папке для отладки
            try (InputStream in = PdfComparison.class.getClassLoader()
                    .getResourceAsStream("filesForTests/cdp2/screenshots/")) {
                if (in != null) {
                    System.out.println("Файлы в папке:");
                    BufferedReader reader = new BufferedReader(new InputStreamReader(in));
                    reader.lines().forEach(System.out::println);
                }
            }
        } else {
            System.out.println("Файл найден: " + resourceUrl);
        }

        // 2. Загружаем эталонное изображение
        InputStream inputStream = PdfComparison.class.getClassLoader()
                .getResourceAsStream("filesForTests/cdp2/screenshots/" + imageName + ".png");
        if (inputStream == null) {
            throw new FileNotFoundException("Файл не найден: " + imageName);
        }
        BufferedImage expectedImage = ImageIO.read(inputStream);

        /*// 3. Сравниваем изображения
        ImageDiff diff = new ImageDiffer().makeDiff(expectedImage, currentImage);

        if (diff.hasDiff()) {
            System.out.println("Скриншоты различаются!");
            deletePreviousScreenshot();// Удаляем старый diff каждый раз перед получением нового
            String projectDir = System.getProperty("user.dir");
            File buildDir = new File(projectDir + "/test-cdp2/build/screenshot-diffs");
            if (!buildDir.exists()) {
                buildDir.mkdirs(); // Создаём папку, если её нет
            }
            File diffFile = new File(buildDir, "diff.png");

            ImageIO.write(diff.getMarkedImage(), "PNG", diffFile);
            // Прикрепляем к Allure
            Allure.addAttachment("Visual Diff", "image/png",
                    new FileInputStream(diffFile), "png");// Сохраняем разницу
        }*/
    }
    //======Очистка папки build от скриншотов, в случае если скриншоты различаются
    public static void deletePreviousScreenshot() {
        File diffFile = new File("test-cdp2/build/screenshot-diffs/diff.png");
        if (diffFile.exists()) {
            diffFile.delete(); // Удаляем старый diff каждый раз перед получением нового
        }
    }

    public static void pdfComparee(SelenideElement pdfArea, String imageName) throws IOException {

        pdfArea.shouldBe(visible);

        WebDriver driver = getWebDriver();

        BufferedImage actualImage = new AShot()
                .takeScreenshot(driver, pdfArea)
                .getImage();

        String expectedPath =
                "filesForTests/cdp2/screenshots/" + imageName + ".png";

        InputStream inputStream = PdfComparison.class
                .getClassLoader()
                .getResourceAsStream(expectedPath);

        if (inputStream == null) {
            throw new FileNotFoundException(
                    "Эталонный скриншот не найден: " + expectedPath
            );
        }

        BufferedImage expectedImage = ImageIO.read(inputStream);

        ImageDiff diff = new ImageDiffer()
                .makeDiff(expectedImage, actualImage);

        if (diff.hasDiff()) {

            File diffDir = new File("build/screenshot-diffs");

            if (!diffDir.exists() && !diffDir.mkdirs()) {
                throw new IOException(
                        "Не удалось создать папку: " + diffDir.getAbsolutePath()
                );
            }

            File diffFile = new File(
                    diffDir,
                    imageName + "_diff.png"
            );

            File actualFile = new File(
                    diffDir,
                    imageName + "_actual.png"
            );

            ImageIO.write(diff.getMarkedImage(), "PNG", diffFile);
            ImageIO.write(actualImage, "PNG", actualFile);

            try (FileInputStream fis = new FileInputStream(diffFile)) {
                Allure.addAttachment(
                        "Visual Diff: " + imageName,
                        "image/png",
                        fis,
                        "png"
                );
            }

            try (FileInputStream fis = new FileInputStream(actualFile)) {
                Allure.addAttachment(
                        "Actual Screenshot: " + imageName,
                        "image/png",
                        fis,
                        "png"
                );
            }

            throw new AssertionError(
                    "Скриншот отличается от эталона: " + imageName
            );
        }
    }
}