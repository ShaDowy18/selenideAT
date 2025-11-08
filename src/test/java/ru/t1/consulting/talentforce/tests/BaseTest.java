package ru.t1.consulting.talentforce.tests;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import ru.t1.consulting.talentforce.TFProject;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.helper.MailHogHelper;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class BaseTest implements TFProject {


    public static MailHogHelper getMailHogHelper() {
        return new MailHogHelper();
    }

    @Step("Обновление страницы")
    public void refreshPage() {
        Selenide.refresh();
    }

    @Step("Выйти из системы")
    public void logOut() {
        closeWebDriver();
    }

    //todo это нужно проверять через rest-assured
    @Step("Проверка активности Telegram-сессии")
    protected boolean checkTelegramSession() {
        given()
                .baseUri(TestConfig.config.url())
                .basePath("/index.php?module=HRPAC_TELEGRAM_MESSAGES&action=get_telegram_sessions")
                .contentType(ContentType.JSON)
                .when().get()
                .then()
                .statusCode(200);
        return true;
    }

    /**
     * Получить список файлов из архива
     */
    public List<String> getFilesNameFromArchive(File archive) {
        List<String> name = new ArrayList<>();
        try (ZipInputStream zin = new ZipInputStream(new FileInputStream(archive))) {
            ZipEntry entry;
            while ((entry = zin.getNextEntry()) != null) {
                name.add(entry.getName()); // получим название файла
                zin.closeEntry();
            }
        } catch (Exception ex) {
            System.out.println(ex.getMessage());
        }
        return name;
    }

    @Step("Проверка содержимого документа")
    public void checkDownloadWordDocument(File document, String expectedDocumentText) {
        String fileName = document.getAbsolutePath();
        String docText = null;
        try (XWPFDocument doc = new XWPFDocument(
                Files.newInputStream(Paths.get(fileName)))) {
            XWPFWordExtractor xwpfWordExtractor = new XWPFWordExtractor(doc);
            docText = xwpfWordExtractor.getText();
        } catch (IOException e) {
            e.printStackTrace();
        }
        assertThat(docText).contains(expectedDocumentText);
    }

    @Step("Получить текст документа")
    public String getDownloadWordDocument(File document) {
        String fileName = document.getAbsolutePath();
        String docText = null;
        try (XWPFDocument doc = new XWPFDocument(
                Files.newInputStream(Paths.get(fileName)))) {
            XWPFWordExtractor xwpfWordExtractor = new XWPFWordExtractor(doc);
            docText = xwpfWordExtractor.getText();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return docText;
    }


//    @SneakyThrows
//    public List<String> getFilesNameFromArchive(File archive) {
//        List<String> resumeNames = new ArrayList<>();
//        ZipFile resumes = new ZipFile(archive.getAbsoluteFile());
//        for (Enumeration<? extends ZipEntry> iter = resumes.entries(); iter.hasMoreElements(); ) {
//            ZipEntry ze = iter.nextElement();
//            resumeNames.add(ze.getName());
//        }
//        return resumeNames;
//    }

}
