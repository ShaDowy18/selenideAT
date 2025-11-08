package ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates;

import com.codeborne.selenide.ClickOptions;
import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.SneakyThrows;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.assertj.core.api.SoftAssertions;
import ru.t1.consulting.talentforce.pages.candidates.CandidatePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

import java.io.File;
import java.io.FileInputStream;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Condition.attribute;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Класс для работы с модальным окном "Импорта кандидата"
 */
public class ImportingCandidateModalWindow extends ModalWindow {

    SelenideElement addDocumentCheckbox = getSelf().$x(".//label[@class='el-checkbox custom-checkbox']");
    SelenideElement uploadArea = $x("//input[@type='file' and @class='el-upload__input']");

    public ImportingCandidateModalWindow() {
        super("Импорт кандидатов");
    }

    @Step("Нажать на кнопку Импортировать варианта {importingType}")
    public ImportingCandidateModalWindow clickImportType(String importingType) {
        $x("//div[./p[text()='" + importingType + "']]//button").click();
        return this;
    }

    @Step("Проверить отображение элементов окна группового импорта кандидатов")
    public ImportingCandidateModalWindow checkElemsOfGroupImport() {
        step("- текст \"Резюме кандидатов будут распознаны и автоматически добавлены в систему.\"", () ->
                getSelf().$x(".//p[contains(@class, 'core__text')]").shouldBe(Condition.visible)
                        .shouldHave(Condition.text("Резюме кандидатов будут распознаны и автоматически добавлены в систему")));
        step("- источник для резюме (по умолчанию выбрано Архив)", () ->
                getSelf().$x(".//div[@data-name='hrpac_source_name']//input").shouldBe(Condition.visible, Condition.enabled)
                        .shouldHave(Condition.value("Архив")));
        step("- поле загрузки файлов с текстом \"Выберите файл Или перетащите сюда Размер одного файла не более 20 Мб в PDF, DOC, DOCX, RTF формате\"", () ->
                getSelf().$x(".//div[@class='upload-area']").shouldBe(Condition.visible, Condition.enabled)
                        .shouldHave(Condition.text("Выберите файл\nИли перетащите сюда\nРазмер одного файла не более 20 Мб в PDF, DOC, DOCX, RTF формате")));
        step("- кнопка \"Выберите файл\"", () ->
                RegularButton.byText("Выберите файл", getSelf()).checkVisible(true).checkClickable(true));
        step("- кнопка \"Отменить\"", () ->
                RegularButton.byText("Отменить", getSelf()).checkVisible(true).checkClickable(true));
        return this;
    }

    @Step("Проверить, что отображаются элементы:")
    public ImportingCandidateModalWindow checkElemsOfTemplateImport() {
        step("- текст \"Кандидаты будут загружены, даже если часть ячеек пуста.\"", () -> {
            getSelf().$x(".//p[contains(@class, 'core__text')][1]").shouldBe(Condition.visible)
                    .shouldHave(Condition.text("Кандидаты будут загружены, даже если часть ячеек пуста."));
            getSelf().$x(".//p[contains(@class, 'core__text')][2]").shouldBe(Condition.visible)
                    .shouldHave(Condition.text("Если потребуется, вы можете отменить результат."));
        });
        step("- ссылка на скачивание шаблона", () ->
                getSelf().$x(".//a[@class='template__link']").shouldBe(Condition.visible, Condition.enabled)
                        .shouldHave(text("скачать шаблон")));
        checkUploadArea("шаблоны в XLSX формате");
        step("- кнопка \"Отменить\"", () ->
                RegularButton.byText("Отменить", getSelf()).checkClickable(true));
        return this;
    }

    public void checkUploadArea(String textMessage) {
        step("- кнопка \"Выберите файл\" в поле загрузки файлов", () ->
                RegularButton.byText("Выберите файл", $x("//div[@class='el-upload-dragger']")).checkVisible(true).checkClickable(true));
        step("- поле загрузки файлов с текстом \"Перетащите сюда файл для загрузки шаблоны в XLSX формате\"", () ->
                getSelf().$x(".//div[@class='el-upload-dragger']").shouldBe(Condition.visible, Condition.enabled)
                        .shouldHave(Condition.text("Или перетащите сюда")));
        step("- текст под полем загрузки файлов \"шаблоны в XLSX формате\"", () ->
                getSelf().$x(".//div[@class='el-upload-dragger']/following::p[1]").shouldBe(Condition.visible, Condition.enabled)
                        .shouldHave(Condition.text(textMessage)));
    }

    @Step("Нажать на ссылку с текстом скачать шаблон")
    @SneakyThrows
    public File downloadImportTemplate() {
        return getSelf().$x(".//a[@class='template__link']").download(new DownloadFilter());
    }

    @Step("Проверить содержание шаблона импорта")
    @SneakyThrows
    public void checkDownloadImportTemplate(File document) {
        FileInputStream file = new FileInputStream(document.getAbsolutePath());
        Sheet sheet = new XSSFWorkbook(file).getSheetAt(0);
        Row rowHeader = sheet.getRow(0);
        SoftAssertions softAssertions = new SoftAssertions();
        softAssertions.assertThat(rowHeader.getCell(0).toString()).isEqualTo("Фамилия");
        softAssertions.assertThat(rowHeader.getCell(1).toString()).isEqualTo("Имя");
        softAssertions.assertThat(rowHeader.getCell(2).toString()).isEqualTo("Отчество");
        softAssertions.assertThat(rowHeader.getCell(3).toString()).isEqualTo("Пол");
        softAssertions.assertThat(rowHeader.getCell(4).toString()).isEqualTo("Дата рождения");
        softAssertions.assertThat(rowHeader.getCell(5).toString()).isEqualTo("Город");
        softAssertions.assertThat(rowHeader.getCell(6).toString()).isEqualTo("Телефон");
        softAssertions.assertThat(rowHeader.getCell(7).toString()).isEqualTo("Почта");
        softAssertions.assertThat(rowHeader.getCell(8).toString()).isEqualTo("Источник привлечения");
        softAssertions.assertThat(rowHeader.getCell(9).toString()).isEqualTo("Ссылка на резюме");
        softAssertions.assertThat(rowHeader.getCell(10).toString()).isEqualTo("Должность");
        softAssertions.assertThat(rowHeader.getCell(11).toString()).isEqualTo("Оклад");
        softAssertions.assertThat(rowHeader.getCell(12).toString()).isEqualTo("Валюта");
        softAssertions.assertThat(rowHeader.getCell(13).toString()).isEqualTo("Вакансия");
        softAssertions.assertThat(rowHeader.getCell(14).toString()).isEqualTo("Этапы");
        softAssertions.assertThat(rowHeader.getCell(15).toString()).isEqualTo("Дата перевода на этап");
        softAssertions.assertThat(rowHeader.getCell(16).toString()).isEqualTo("Теги");
        softAssertions.assertThat(rowHeader.getCell(17).toString()).isEqualTo("Категория отказа");
        softAssertions.assertThat(rowHeader.getCell(18).toString()).isEqualTo("Причина отказа");
        softAssertions.assertThat(rowHeader.getCell(19).toString()).isEqualTo("Комментарии");
        softAssertions.assertThat(rowHeader.getCell(20).toString()).isEqualTo("Ключ для связи кандидата с загружаемым документом");
        softAssertions.assertThat(sheet.getRow(1).getCell(0).toString())
                .isEqualTo("УДАЛИТЬ ЦВЕТНЫЕ СТРОКИ (С 2 ПО 9 ВКЛЮЧИТЕЛЬНО) ПЕРЕД ИМПОРТОМ БАЗЫ. Не нужно менять столбцы местами или добавлять новые.");
        softAssertions.assertThat(sheet.getRow(2).getCell(0).toString()).isEqualTo("ПРИМЕР ЗАПОЛНЕНИЯ СТРОК");
        softAssertions.assertThat(sheet.getRow(6).getCell(0).toString())
                .isEqualTo("ВАЖНЫЕ КОММЕНТАРИИ, КОТОРЫЕ НУЖНО ПРОЧИТАТЬ, ЧТОБЫ ВСЁ ЗАГРУЗИЛОСЬ БЕЗ ОШИБОК");
        softAssertions.assertAll();
    }

    @Step("Изменить источник резюме")
    public ImportingCandidateModalWindow changeSummarySource(String summarySource) {
        new DropDownListField("Источник для резюме").select(summarySource);
        return this;
    }

    @Step("Загрузка валидного документа")
    public ImportingCandidateModalWindow uploadValidDocument(String filePath) {
        String absolutePath = new File(filePath).getAbsolutePath();
        uploadArea.sendKeys(absolutePath);
        return this;
    }

    @Step("Загрузить недопустимый документ и проверить сообщение об ошибке - {errorMessage}")
    public void uploadInvalidDocument(String filePath, String errorMessage) {
        File file = new File(filePath);
        uploadArea.uploadFile(file);
        getSelf().$x(".//p[@class='content__title red']").shouldHave(text(errorMessage));
    }

    @Step("Загрузить несколько документов")
    public void uploadDocuments(String fileDirPath) {
        File dirResume = new File(fileDirPath);
        File[] resumeFiles = dirResume.listFiles();
        if (resumeFiles != null) {
            uploadArea.uploadFile(resumeFiles);
        }
        getSelf().$x(".//div[@class='load__status']").shouldHave(text("Распознавание файлов резюме"));
    }

    @Step("Проверить отображение элементов окна выполнения импорта кандидатов из файла")
    public ImportingCandidateModalWindow checkGroupImportExecution(String summarySource) {
        step("- текст \"Резюме кандидатов будут распознаны и автоматически добавлены в систему.\"", () ->
                getSelf().$x(".//p[contains(@class, 'core__text')]").shouldBe(Condition.visible)
                        .shouldHave(Condition.text("Резюме кандидатов будут распознаны и автоматически добавлены в систему")));
        step("- источник для резюме (не доступен для редактирования)", () ->
                getSelf().$x(".//div[@data-name='hrpac_source_name']//input").shouldBe(Condition.visible).shouldNotBe(Condition.enabled)
                        .shouldHave(Condition.value(summarySource)));
        checkImportStatus("Распознавание завершено");
        step("- прогресс-бара процесса импорта", () ->
                getSelf().$x(".//div[@class='el-progress-bar']").shouldBe(Condition.visible));
        step("- кнопка \"Завершить\" (после выполнения импорта)", () ->
                RegularButton.byText("Завершить", getSelf()).checkVisible(true).checkClickable(true));
        step("- кнопка \"Отменить\"", () ->
                RegularButton.byText("Отменить", getSelf()).checkVisible(true).checkClickable(true));
        return this;
    }

    @Step("Проверить отображение элементов окна предварительного просмотра импорта кандидатов из таблицы")
    public ImportingCandidateModalWindow checkImportFromTableExecution(String... candidateLastName) {
        step("Проверить отображение текста \"Кандидаты будут загружены, даже если часть ячеек пуста. Если потребуется, вы можете отменить результат\"", () -> {
            getSelf().$x(".//p[contains(@class, 'core__text')][1]").shouldBe(Condition.visible)
                    .shouldHave(Condition.text("Кандидаты будут загружены, даже если часть ячеек пуста."));
            getSelf().$x(".//p[contains(@class, 'core__text')][2]").shouldBe(Condition.visible)
                    .shouldHave(Condition.text("Если потребуется, вы можете отменить результат."));
        });
        step("Проверить отображение ссылки на скачивание шаблона", () ->
                getSelf().$x(".//a[@class='template__link']").shouldBe(Condition.visible, Condition.enabled)
                        .shouldHave(text("скачать шаблон")));
        step("Проверить отображение чек-бокса Импортировать первую строчку(false по умолчанию)", () -> {
            getSelf().$x(".//div[@class= 'switcher']").shouldBe(visible).shouldHave(text("Импортировать первую строку"))
                    .shouldHave(text("Включите, если вы удалили шапку из шаблона"));
            getSelf().$x(".//div[contains(@class, 'el-switch')]").shouldBe(visible, enabled).shouldNotHave(attribute("ariaChecked"));
        });
        step("Проверить отображение таблицы предварительного просмотра (наименование столбцов, данные)", () -> {
            getSelf().$x(".//div[@class='core__table']").shouldBe(Condition.visible);
            getSelf().$$x(".//table[@class='table']/tr[@class='table__row']/td[1]").shouldHave(CollectionCondition.texts(candidateLastName));
            getSelf().$x(".//table[@class='table']/tr[1]/th[1]").shouldHave(text("Фамилия"));
        });
        step("Проверить отображение чек-бокса Добавить файлы резюме", () ->
                addDocumentCheckbox.shouldBe(Condition.visible).shouldHave(text("Добавить файлы резюме")));
        step("Проверить отображение кнопки \"Далее\" (после выполнения импорта)", () ->
                RegularButton.byText("Далее", getSelf()).checkClickable(true));
        step("Проверить отображение кнопки \"Отменить\"", () ->
                RegularButton.byText("Отменить", getSelf()).checkClickable(true));
        return this;
    }


    @Step("Проверить отображение кандидатов в таблице предварительного просмотра")
    public void check(String... candidateLastName) {
        int stringNumber = 2;
        for (String lastName : List.of(candidateLastName)) {
            getSelf().$x(".//table[@class='table']/tr[" + stringNumber + "]/td[1]").shouldHave(text(lastName));
            stringNumber += 1;
        }
    }

    @Step("Активировать свитч \"Импортировать первую строчку\"")
    public ImportingCandidateModalWindow activeSwitchImportFirstLine(boolean expectedActive) {
        SelenideElement switchImportFistLine = getSelf().$x(".//div[@role= 'switch']");
        if (expectedActive)
            if (!Objects.requireNonNull(switchImportFistLine.getAttribute("class")).contains("is-checked"))
                switchImportFistLine.click();
            else if (Objects.requireNonNull(switchImportFistLine.getAttribute("class")).contains("is-checked"))
                switchImportFistLine.click();
        return this;
    }

    @Step("Проставить чек-бокс \"Добавить файлы резюме\"")
    public ImportingCandidateModalWindow clickCheckboxAddResumeFiles(boolean expectedActive) {
        if (expectedActive)
            if (!Objects.requireNonNull(addDocumentCheckbox.getAttribute("class")).contains("is-checked"))
                addDocumentCheckbox.click();
            else if (Objects.requireNonNull(addDocumentCheckbox.getAttribute("class")).contains("is-checked"))
                addDocumentCheckbox.click();
        return this;
    }

    @Step("Проверить, что отображается поле загрузки документов")
    public ImportingCandidateModalWindow checkVisibilityOfDocumentUploadField() {
        checkUploadArea("Размер одного файла не более 20 Мб в PDF, DOC, DOCX, RTF формате");
        return this;
    }

    @Step("Проверить отображение элементов окна статуса импорта кандидатов из таблицы")
    public ImportingCandidateModalWindow checkImportExecutionFromTable(String nameTable) {
        step("Проверить отображение текста \"Кандидаты будут загружены, даже если часть ячеек пуста. " +
                "Если потребуется, вы можете отменить результат.\"", () -> {
            getSelf().$x(".//p[contains(@class, 'core__text')][1]").shouldBe(Condition.visible)
                    .shouldHave(Condition.text("Кандидаты будут загружены, даже если часть ячеек пуста."));
            getSelf().$x(".//p[contains(@class, 'core__text')][2]").shouldBe(Condition.visible)
                    .shouldHave(Condition.text("Если потребуется, вы можете отменить результат."));
        });
        step("Проверить отображение ссылки на скачивание шаблона", () ->
                getSelf().$x(".//a[@class='template__link']").shouldBe(Condition.visible, Condition.enabled)
                        .shouldHave(text("скачать шаблон")));
        step("Проверить отображение наименования загруженного документа", () ->
                getSelf().$x(".//div[@class='load']/p[@class='load__text']").shouldBe(Condition.visible)
                        .shouldHave(text(nameTable)));
        checkImportStatus("Завершено");
        step("Проверить отображение прогресс-бара процесса импорта", () ->
                getSelf().$x(".//div[@class='el-progress-bar']").shouldBe(Condition.visible));
        step("Проверить отображение кнопки \"Завершить\" (после выполнения импорта)", () ->
                getSelf().$x(".//button[.//p[contains(text(),'Завершить')]]").shouldBe(Condition.visible, Condition.enabled)
                        .shouldHave(Condition.text("Завершить")));
        step("Проверить отображение кнопки \"Отменить\"", () ->
                getSelf().$x(".//button[contains(@class, 'button--cancel')]").shouldBe(Condition.visible, Condition.enabled)
                        .shouldHave(Condition.text("Отменить")));
        return this;
    }

    @Step("Проверить, что статус импорта резюме - {status}")
    public ImportingCandidateModalWindow checkImportStatus(String status) {
        getSelf().$x(".//div[@class='load__status']").shouldHave(text(status), Duration.ofSeconds(30));
        return this;
    }

    @Step("Проверить, что кнопка {buttonName} активна - {expectedActivity} ")
    public ImportingCandidateModalWindow checkButtonActivity(String buttonName, boolean expectedActivity) {
        RegularButton.byText(buttonName, getSelf()).checkClickable(expectedActivity);
        return this;
    }

    @Step("Проверить, что кнопка {buttonName} активна - {expectedActivity} ")
    public ImportingCandidateModalWindow checkButtonActivity(String buttonName, boolean expectedActivity, int duration) {
        RegularButton.byText(buttonName, getSelf()).checkClickable(expectedActivity, Duration.ofSeconds(duration));
        return this;
    }

    @Step("Нажать Добавить ещё при добавлении документов при импорте из таблицы")
    public ImportingCandidateModalWindow clickAddMore() {
        clickButton("Добавить ещё");
        return new ImportingCandidateModalWindow();
    }

    @Step("Нажать \"Далее\" на окне с превью импортируемой таблицы")
    public ImportingCandidateModalWindow clickFurther() {
        RegularButton.byText("Далее", getSelf()).checkClickable(true).click();
        return new ImportingCandidateModalWindow();
    }

    @Step("Нажать \"Завершить\" после выполнения импорта")
    public CandidatePage clickComplete() {
        getSelf().$x(".//button[.//p[contains(text(),'Завершить')]]")
                .shouldBe(Condition.visible, Condition.enabled).click(ClickOptions.withTimeout(Duration.ofSeconds(30)));
        getSelf().shouldNotBe(Condition.visible, Duration.ofSeconds(30));
        return new CandidatePage();
    }

    @Step("Нажать \"Отменить\" после выполнения импорта")
    public ImportingCandidateModalWindow clickCancel() {
        clickCancel(false);
        return this;
    }

    @Step("Нажать \"Отменить\" после выполнения импорта")
    public ImportingCandidateModalWindow clickCancel(boolean expectedWindowVisible) {
        getSelf().$x(".//button[contains(@class, 'cancel')]").shouldBe(Condition.visible, Condition.enabled).click();
        if (expectedWindowVisible) {
            getSelf().shouldBe(visible);
        } else {
            getSelf().shouldNotBe(visible, Duration.ofSeconds(20));
        }
        return this;
    }

    @Step("Проверить, что кандидат удален - {deleteCandidate}")
    public ImportingCandidateModalWindow checkDeleteCandidate(String idCandidate, boolean deleteCandidate) {
        if (deleteCandidate) {
            assertThat(sql.getSQLCandidates().getDeleteFieldCandidate(idCandidate)).isNull();
            assertThat(sql.getSQLCandidates().getDeleteFieldCandidateDocuments((idCandidate))).isNull();
            assertThat(sql.getSQLCandidates().getDeleteFieldMeansOfCommunication(idCandidate)).hasSize(0);
//            assertThat(sql.getSQLCandidates().getDeleteCandidateResume(idCandidate)).hasSize(0);
        } else {
            assertThat(sql.getSQLCandidates().getDeleteFieldCandidate(idCandidate)).isEqualTo(false);
            assertThat(sql.getSQLCandidates().getDeleteFieldCandidateDocuments((idCandidate))).isEqualTo(false);
            assertThat(sql.getSQLCandidates().getDeleteFieldMeansOfCommunication(idCandidate)).isNotEmpty().contains(false);
//            assertThat(sql.getSQLCandidates().getDeleteCandidateResume(idCandidate)).isNotEmpty().contains(false);
        }
        return this;
    }

    @Step("Проверить, что кандидат удален - {deleteCandidate} при импорте из таблицы")
    public ImportingCandidateModalWindow checkDeleteCandidateWhenCancelImportFromTable(String idCandidate, boolean deleteCandidate) {
        assertThat(sql.getSQLCandidates().getDeleteFieldCandidate(idCandidate)).isEqualTo(deleteCandidate ? null : false);
        assertThat(sql.getSQLCandidates().getDeleteFieldMeansOfCommunication(idCandidate, "phone")).isEqualTo(deleteCandidate ? null : false);
        assertThat(sql.getSQLCandidates().getDeleteFieldMeansOfCommunication(idCandidate, "email")).isEqualTo(deleteCandidate ? null : false);
        return this;
    }

    @Step("Проверить, что при удалении не создались новые пустые записи")
    public void checkNoEmptyRecordsAfterDeleting() {
        assertThat(sql.getSQLCandidates().getLastCandidate().getCreated_by()).isNotNull();
    }
}
