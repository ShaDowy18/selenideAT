package ru.t1.consulting.talentforce.pages.elements.tabs;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import lombok.SneakyThrows;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.DocumentTable;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.io.File;
import java.time.Duration;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;

@Id(value = "pane-documents")
@Title(name = "Документы")
public class DocumentTab extends Element {

    @Getter
    DocumentTable documentTable = new DocumentTable();

    ElementsCollection listDocument = $$x("//div[@class='document-tab documents']//tr[@class = 'el-table__row table-row']");
    SelenideElement loadingMask = $x("//div[@class='el-loading-mask']");

    public DocumentTab() {
        super($x("//div[@id='pane-documents']"));
    }

    @Step("Проверка присутствия документов")
    public DocumentTab checkPresenceDocuments(boolean expectedPresence) {
        $x("//div[contains(@class,'document-tab__alert')]")
                .should(expectedPresence ? not(visible) : text("Нет прикрепленных документов"));
        return this;
    }

    @Step("Загрузить документ")
    public DocumentTab uploadDocument(final String filePath) {
        String absolutePath = new File(filePath).getAbsolutePath();
        $x("//input[@type='file' and @name='filename_file']").sendKeys(absolutePath);
        loadingMask.shouldNotBe(Condition.visible, Duration.ofSeconds(10));
        return this;
    }

    @Step("Проверка сообщения о превышении размера файла")
    public DocumentTab checkErrorMessage() {
        $x("//p[@class='content__title red']")
                .shouldBe(Condition.visible)
                .shouldHave(text("Документы не более 20 Мб"));
        return this;
    }

    @Step("Проверить атрибуты последнего загруженного документа")
    public void checkDocument(String fileName, UserModel user, String date) {
        SelenideElement document = listDocument.get(0);
        document.$x(".//td[contains(@class, 'column_5')]").shouldBe(clickable).shouldHave(text(fileName));
        document.$x(".//td[contains(@class, 'column_6')]").shouldHave(text(date));
        document.$x(".//td[contains(@class, 'column_7')]")
                .shouldHave(text(user.getLast_name() + " " + user.getFirst_name()));
    }

    @Step("Получить количество прикрепленных документов")
    public int getCountDocuments() {
        return listDocument.size();
    }

    @Step("Проверить, что количество прикрепленных документов = {countDocuments}")
    public DocumentTab checkCountDocuments(int countDocuments) {
        listDocument.shouldHave(CollectionCondition.size(countDocuments));
        return this;
    }

    @Step("Скачать последний прикрепленный документ")
    @SneakyThrows
    public File downloadVacancyDocument() {
        return listDocument.get(0).$x(".//td[contains(@class, 'column_5')]").download(new DownloadFilter());
    }

    @Step("Удалить последний прикрепленный документ")
    public DocumentTab deleteDocument() {
        actions().moveToElement(listDocument.get(0)).perform();
        listDocument.get(0).$x(".//button").click();
        new ModalWindow("Удалить документ", ModalWindow.SearchStrategy.ROOT_ELEMENT).clickOk();
        return this;
    }
}
