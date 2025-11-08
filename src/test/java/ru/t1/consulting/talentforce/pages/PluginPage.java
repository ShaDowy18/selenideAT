package ru.t1.consulting.talentforce.pages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.Select;
import ru.t1.consulting.talentforce.utils.annotation.Page;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.Set;

import static com.codeborne.selenide.Selenide.$;
import static org.assertj.core.api.Fail.fail;

/**
 * Страница для работы с плагином
 */

@Page(url = "")
public class PluginPage extends BasePage {

    //Выпадающий список вакансий (select)
    private final String listVacancySelect = "//select[@name='vacancy']/option[contains(text(),'%s')][1]";
    //Выпадающий список вакансий (span)
    private final String listVacancySpan = "//div[@class='dropdown-menu open']/ul//span[contains(text(),'%s')][1]";
    SelenideElement menuServers = $(By.xpath("//span[@id='mark_controller']"));
    SelenideElement newServer = $(By.xpath("//input[@name='edit_controller']"));
    SelenideElement addServer = $(By.xpath("//button[@name='button_insert']"));
    SelenideElement save = $(By.xpath("//button[@id='button_save']"));
    SelenideElement authPage = $(By.xpath("//h3[text()='Войти в T1 TalentForce']"));
    SelenideElement loginEdit = $(By.xpath("//input[@id='user_name']"));
    SelenideElement passwordEdit = $(By.xpath("//input[@id='username_password']"));
    SelenideElement buttonEnter = $(By.xpath("//button[@id='bigbutton']"));
    SelenideElement vacancySelect = $(By.xpath("//select[@name='vacancy']"));
    SelenideElement textComment = $(By.xpath("//div[@data-name='comment']//span[@class='new']/textarea"));
    SelenideElement loadCandidate = $(By.xpath("//button[text()='Загрузить']"));
    SelenideElement updateCandidate = $(By.xpath("//button[@id='update']")); //Кнопка "Обновить"
    SelenideElement linkToCandidate = $(By.xpath("//a[@class='link']"));
    SelenideElement checkBoxShowUser = $(By.xpath("//input[@name='show-user']")); //Чекбок "Отображать имя пользователя"
    SelenideElement checkBoxShowHost = $(By.xpath("//input[@name='show-host']")); //Чекбок "Отображать имя хоста"
    SelenideElement checkBoxShowJobs = $(By.xpath("//input[@name='show-jobs']")); //Чекбок "Отображать опыт работы"
    SelenideElement lastVacancy = $(By.xpath("//select[@name='vacancy']/option[last()]")); // последняя вакансия в списке
    SelenideElement checkBoxRespond = $(By.xpath("//input[@name='self_response']")); //Чекбок "Откликнуться"
    SelenideElement amountSimilarCandidates = $(By.xpath("(//span[@class='hr_amounts'])[1]")); //Количество дублей кандидата
    SelenideElement buttonNextCandidate = $(By.xpath("//button[@id='hr_next']")); //Кнопка перехода к следующему кандидату
    private String oldWindowHandle;


    @Step("Добавление контура в настройки плагина")
    public PluginPage addSaveServer(final String nameServer) {
        newServer.click();
        newServer.clear();
        newServer.sendKeys(nameServer);
        addServer.click();
        save.click();
        return this;
    }

    @Step("Клик по кнопке \"Save\"")
    public PluginPage clickButtonSave() {
        save.click();
        return this;
    }

    @Step("Проставление чекбокса \"Отображать имя пользователя\"")
    public PluginPage clickDisplayUserName() {
        checkBoxShowUser.click();
        return this;
    }

    @Step("Проставление чекбокса \"Отображать имя хоста\"")
    public PluginPage clickDisplayHostName() {
        checkBoxShowHost.click();
        return this;
    }

    @Step("Проставление чекбокса \"Отображать опыт работы\"")
    public PluginPage clickDisplayWorkExperience() {
        checkBoxShowJobs.click();
        return this;
    }

    @Step("Проставление чекбокса \"Откликнуться\"")
    public PluginPage clickRespond() {
        checkBoxRespond.click();
        return this;
    }

    @Step("Авторизация в систему TalentForce")
    public PluginPage loginCRM(final String login, final String password) {
        Selenide.switchTo().window(1);
        loginEdit.click();
        loginEdit.sendKeys(login);
        passwordEdit.click();
        passwordEdit.sendKeys(password);
        buttonEnter.click();
        return this;
    }

    @Step("Выбор вакансии из списка")
    public PluginPage selectVacancy(final String vacancy) {
//        vacancySelect.click();
//        loading(vacancyChoose);
//        vacancyChoose.click();
        Select dropdown = new Select($(By.xpath("//select[@name='vacancy']")));
        dropdown.selectByIndex(2);
        return this;
    }

    @Step("Добавление комментария")
    public PluginPage addComment(final String comment) {
        textComment.click();
        textComment.sendKeys(comment);
        return this;
    }

    @Step("Клик по кнопке \"Загрузить\"")
    public PluginPage clickLoad() {
        loadCandidate.click();
        Selenide.sleep(3000);
        return this;
    }

    @Step("Клик по кнопке \"Обновить\"")
    public PluginPage clickUpdate() {
        updateCandidate.click();
        Selenide.sleep(3000);
        return this;
    }

    @Step("Клик по кнопке \"Следующий кандидат >\"")
    public PluginPage clickNextCandidate() {
        buttonNextCandidate.click();
        Selenide.sleep(1000);
        return this;
    }

    @Step("Переход в карточку кандидата на стейдже")
    public PluginPage linkToCandidateAtStage() {
        linkToCandidate.shouldBe(Condition.visible);
        linkToCandidate.click();
        WebDriverRunner.getWebDriver().switchTo().window(oldWindowHandle);
        return this;
    }

    @Step("Вызов плагина через сочетание клавиш \"Alt+S\"")
    public PluginPage callPlugin() {
        Selenide.sleep(2000);
        Set<String> oldWindowsSet = WebDriverRunner.getWebDriver().getWindowHandles();
        oldWindowHandle = oldWindowsSet.iterator().next();
        try {
            Robot rb = new Robot();
            rb.keyPress(KeyEvent.VK_ALT);
            rb.keyPress(KeyEvent.VK_S);
            rb.keyRelease(KeyEvent.VK_ALT);
            rb.keyRelease(KeyEvent.VK_S);
        } catch (AWTException e) {
            fail("Робот не работает");
        }
        Selenide.sleep(5000);
        Set<String> newWindowsSet = WebDriverRunner.getWebDriver().getWindowHandles();
        newWindowsSet.removeAll(oldWindowsSet);
        String newWindowHandle = newWindowsSet.iterator().next();
        WebDriverRunner.getWebDriver().switchTo().window(newWindowHandle);
        return this;
    }

    @Step("Получить значение поля: {fieldName}")
    public String getFieldValue(FieldName fieldName, String version) {
        //Локатор значения поля по его наименованию
        String fieldValue = "//div[@data-name='%s']/span[@class='%s']";
        SelenideElement field = $(By.xpath(String.format(fieldValue, fieldName.toString(), version)));
        return field.getText();
    }

    @Step("Получить количесвто дублей кандидата в система")
    public int getAmountSimilarCandidates() {
        amountSimilarCandidates.shouldBe(Condition.visible);
        return Integer.parseInt(amountSimilarCandidates.getText());
    }

    @Step("Выбрать кандидата для обновления по совпадающему ФИО")
    public PluginPage selectCandidateForUpdate() {
        for (int i = 1; i <= getAmountSimilarCandidates(); i++)
            if (getFieldValue(FieldName.LastName, "new").equals(getFieldValue(FieldName.LastName, "crm"))
                    && getFieldValue(FieldName.FirstName, "new").equals(getFieldValue(FieldName.FirstName, "crm"))
                    && getFieldValue(FieldName.MiddleName, "new").equals(getFieldValue(FieldName.MiddleName, "crm"))) {
                clickUpdate();
                break;
            } else
                clickNextCandidate();
        return this;
    }


    public enum FieldName {
        LastName("last_name"),
        FirstName("first_name"),
        MiddleName("middle_name"),
        Location("location"),
        BirthDate("birth_date"),
        Gender("gender"),
        Specialty("specialty"),
        WorkExperience("experience"),
        LastWork("last_work"),
        LastPost("last_post"),
        ResumeUrl("resume_url");

        @Getter
        private final String value;

        FieldName(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

}


