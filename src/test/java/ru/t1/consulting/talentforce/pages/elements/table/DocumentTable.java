package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.CollectionCondition;
import io.qameta.allure.Step;
import lombok.Getter;
import lombok.SneakyThrows;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;
import static ru.t1.consulting.talentforce.pages.elements.table.DocumentTable.DocumentTableColumns.*;

/**
 * Таблица документов
 */
public class DocumentTable extends Table {

    private final String row = ".//div[contains(@class,'el-table__body-wrapper')]//tr[.//*[contains(text(),'%s')]]";

    public DocumentTable() {
        super($x("//div[contains(@class,'table__wrapper document-tab__list')]"));
    }

    @Step("Проверить видимость таблицы")
    public DocumentTable checkTableVisibility() {
        getSelf().shouldBe(visible);
        return this;
    }

    @Step("Проверить количество документов")
    public DocumentTable checkCountDocuments(int count) {
        getRows().shouldHave(CollectionCondition.size(count));
        return this;
    }

    @Step("Проверить видимость документа")
    public DocumentTable checkDocumentVisible(String name, boolean expectedVisible) {
        checkVisibleByColumnName(FILE_NAME.name, name, expectedVisible);
        return this;
    }

    @Step("Проверить значение поля")
    public DocumentTable checkDocumentField(DocumentTableColumns header, String fileName, String value) {
        getCell(header.getName(), fileName).shouldHave(text(value));
        return this;
    }

    @Step("Проверить значение документа")
    public void checkDocumentFields(String fileName, LocalDateTime dateTime, UserModel user) {
        checkDocumentVisible(fileName, true);
        LocalDateTime localDateTime = isRemote ? dateTime.minusHours(3) : dateTime;
        String dateTimeStr = localDateTime.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm"));
        getCell(FILE_NAME.getName(), fileName).hover().shouldHave(text(fileName));
        getCell(DATE_AND_TIME.getName(), fileName).hover().shouldHave(text(dateTimeStr));
        getCell(AUTHOR.getName(), fileName).hover().shouldHave(text(user.getLast_name() + " " + user.getFirst_name()));
        getRow(fileName).get(getRow(fileName).size() - 1).hover().shouldBe(clickable);
    }

    @Step("Скачать документ")
    @SneakyThrows
    public File downloadDocument(String name) {
        return getSelf()
                .$x(String.format(row, name)).$x("./td[1]")
                .download(new DownloadFilter());
    }

    @Step("Удалить документ")
    public DocumentTable deleteDocument(String name) {
        getSelf().$x(".//tr[.//*[contains(text(),'" + name + "')]]/td[4]//button").click();
        new ModalWindow("Удалить документ").clickOk();
        return this;
    }

    @Getter
    public enum DocumentTableColumns {
        FILE_NAME("Файл"),
        DATE_AND_TIME("Дата и время загрузки"),
        AUTHOR("Автор");

        private final String name;

        DocumentTableColumns(String name) {
            this.name = name;
        }
    }
}
