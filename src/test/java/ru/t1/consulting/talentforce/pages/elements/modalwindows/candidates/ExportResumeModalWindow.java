package ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import lombok.SneakyThrows;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.assertj.core.api.SoftAssertions;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Condition.*;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;

public class ExportResumeModalWindow extends ModalWindow {
    public ExportResumeModalWindow() {
        super("Экспорт резюме в XLS");
    }

    @Step("Нажать кнопку Выбрать все")
    public ExportResumeModalWindow clickSelectAll() {
        RegularButton.byText("Выбрать все", getSelf()).click();
        return this;
    }

    @Step("Выбрать поле для экспорта")
    public ExportResumeModalWindow clickSelectField(ColumnResume field) {
        SelenideElement el =
                getSelf().$x(".//label[not(contains(@class,'is-disabled')) and .//*[text()='" + field.columnName + "']]");
        if (!Objects.requireNonNull(el.getAttribute("class")).contains("is-checked"))
            el.click();
        return this;
    }

    @Step("Проверить, что чекбокс ФИО не доступен для снятия")
    public ExportResumeModalWindow checkDisableFIO() {
        getSelf().$x(".//label[contains(@class,'is-disabled')]").shouldHave(text("ФИО"));
        return this;
    }

    public ExportResumeModalWindow checkCheckboxes(boolean expectedChecked) {
        step("Проверить, что все чек-боксы находятся в состоянии: " + expectedChecked, () ->
                getSelf().$$x(".//label[not(contains(@class,'is-disabled'))]")
                        .asFixedIterable()
                        .forEach(el -> {
                            el.shouldBe(visible);
                            if (expectedChecked) {
                                el.shouldHave(attributeMatching("class", ".*is-checked"));
                            } else el.shouldHave(attribute("class", "el-checkbox custom-checkbox"));
                        }));
        return this;
    }

    @Step("Проверить активность поля для экспорта")
    public ExportResumeModalWindow checkCheckboxActivity(ColumnResume field, boolean expectedChecked) {
        SelenideElement el =
                getSelf().$x(".//label[not(contains(@class,'is-disabled')) and .//*[text()='" + field.columnName + "']]");
        el.shouldBe(visible);
        if (expectedChecked) {
            el.shouldHave(attributeMatching("class", ".*is-checked"));
        } else el.shouldHave(attribute("class", "el-checkbox custom-checkbox"));
        return this;
    }

    @Step("Нажать кнопку Отменить")
    public void clickButtonCancel() {
        RegularButton.byText("Отменить", getSelf()).click();
        getSelf().shouldNotBe(visible);
    }

    @Step("Нажать кнопку Сохранить")
    @SneakyThrows
    public File clickButtonSave() {
        return getSelf().$x(".//button[.//p[contains(text(),'Сохранить')]]").download(new DownloadFilter());
    }

    @Step("Проверить содержание шаблона импорта")
    @SneakyThrows
    public ExportResumeModalWindow checkDownloadExportFile(File document, CandidateModel... candidate) {
        FileInputStream file = new FileInputStream(document.getAbsolutePath());
        Sheet sheet = new XSSFWorkbook(file).getSheetAt(0);
        Row rowHeader = sheet.getRow(0);
        SoftAssertions softAssertions = new SoftAssertions();
        for (ColumnResume columns : ColumnResume.values()) {
            softAssertions.assertThat(rowHeader.getCell(columns.numberColumn).toString()).isEqualTo(columns.columnName);
        }
        List<CandidateModel> candidates = List.of(candidate);
        List<String> checkedName = new ArrayList<>();
        for (int i = 1; i <= candidates.size(); i++) {
            checkedName.add(sheet.getRow(i).getCell(0).toString());
        }
        for (CandidateModel cand : candidates) {
            softAssertions.assertThat(checkedName).contains(cand.getName());
        }
        softAssertions.assertAll();
        return this;
    }

    //@Step("Проверить поле {column.columnName} файла импорта")
    @SneakyThrows
    public void checkFieldOfDownloadExportFile(File document, ColumnResume column, int rowNumber, String value) {
        checkFieldOfDownloadExportFile(document, column, rowNumber, column.numberColumn, value);
    }

    @SneakyThrows
    public ExportResumeModalWindow checkFieldOfDownloadExportFile(File document, ColumnResume column, int rowNumber, int columnNumber, String value) {
        step("Проверить, что поле \"" + column.columnName + "\" - " + value, () -> {
            FileInputStream file = new FileInputStream(document.getAbsolutePath());
            Sheet sheet = new XSSFWorkbook(file).getSheetAt(0);
            Row row = sheet.getRow(rowNumber);
            assertThat(row.getCell(columnNumber).toString()).isEqualTo(value);
        });
        return this;
    }

    public enum ColumnResume {
        FIO("ФИО", 0),
        LINK("Ссылка на кандидата в НОТА ЮНИОН", 1),
        DATE_ENTERED("Дата добавления", 2),
        DATE_EDIT("Дата изменения", 3),
        DATE_BIRTHDAY("Дата рождения", 4),
        MALE("Пол", 5),
        PHONE("Контакты_phone", 6),
        EMAIL("Контакты_email", 7),
        TELEGRAM("Контакты_telegram", 8),
        SKYPE("Контакты_skype", 9),
        SITE("Контакты_site", 10),
        LINKEDIN("Контакты_linkedin", 11),
        FACEBOOK("Контакты_facebook", 12),
        HABR("Контакты_habr", 13),
        OPD("Статус согласия на ОПД", 14),
        CITIZENSHIP("Гражданство", 15),
        SALARY("Зарплатные ожидания", 16),
        LAST_JOB("Последнее место работы", 17),
        SPECIALIZATION("Последняя специальность", 18),
        EXPERIENCE("Опыт Работы", 19),
        DATE_UPDATE("Дата обновления резюме", 20),
        RESUME_LINK("Ссылка на резюме", 21),
        DESIRABLE_POSITION("Желаемая должность", 22),
        ABOUT_ONESELF("О себе", 23);

        @Getter
        private final String columnName;
        private final int numberColumn;

        ColumnResume(String columnName, int numberColumn) {
            this.columnName = columnName;
            this.numberColumn = numberColumn;
        }
    }

}