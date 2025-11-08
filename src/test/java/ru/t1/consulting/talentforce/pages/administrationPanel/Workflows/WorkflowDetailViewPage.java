package ru.t1.consulting.talentforce.pages.administrationPanel.Workflows;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.*;

/**
 * Класс для работы со страницей просмотра карточки процесса
 */

@BackPage
@Title(name = "Процессы")
@Page(url = "/index.php?module=AOW_WorkFlow&action=DetailView&record={0}")
public class WorkflowDetailViewPage extends BasePage {

    SelenideElement lastRecordCreateProcess = $x("(//table[contains(@class,'table-responsive')]//tr[contains(@class,'RowS1')])[1]");

    @Step("Проверить значение поля \"{nameField}\"")
    public WorkflowDetailViewPage checkFieldValue(String nameField, String value) {
        String fieldValue = "(//div[@id='tab-content-0']//div[contains(.,'%s')]/following::div[contains(@class,'detail-view-field')])[1]";
        $x(String.format(fieldValue, nameField)).shouldHave(Condition.exactText(value));
        return this;
    }

    @Step("Проверить дату и статус последнего процесса")
    public WorkflowDetailViewPage checkStatusLastProcess(String date) {
        openControlProcessPanel();
        lastRecordCreateProcess.$x("./td[3]").shouldHave(Condition.exactText("Завершена"));
        lastRecordCreateProcess.$x("./td[4]").shouldHave(Condition.exactText(date));
        return this;
    }

    @Step("Проверить наименование последнего процесса")
    public void checkNameProcess(String name) {
        openControlProcessPanel();
        lastRecordCreateProcess.$x("./td[2]").shouldHave(Condition.exactText(name));
    }

    @Step("Раскрыть/закрыть панель \"Контроль процесса\"")
    public void openControlProcessPanel() {
        SelenideElement tabControlProcess = $x("//a[@id='subpanel_title_aow_processed']");
        SelenideElement tableControlProcess = $x("//table[@class='list view table-responsive subpanel-table footable footable-1 breakpoint-lg']");
        if (!tableControlProcess.isDisplayed())
            tabControlProcess.click();
        refresh();
    }

    @Step("Удалить процесс")
    public void deleteWorkflow() {
        $(By.id("delete_button")).click();
        Selenide.switchTo().alert().accept();
    }

}
