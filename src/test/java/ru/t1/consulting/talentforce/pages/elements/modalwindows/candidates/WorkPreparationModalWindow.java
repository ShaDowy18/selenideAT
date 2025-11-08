package ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.SelectionStageCandidateTab;

import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.value;
import static com.codeborne.selenide.Selenide.*;
import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.PHONE_NUMBER;

/**
 * Класс для работы с модальным окном "Заявка на выход нового сотрудника"
 */
public class WorkPreparationModalWindow extends ModalWindow {

    /* Основные данные */
    SelenideElement lastName = $x(".//input[@name='last_name']");
    SelenideElement firstName = $x(".//input[@name='first_name']");
    SelenideElement middleName = $x(".//input[@name='middle_name']");
    SelenideElement birthDay = $x(".//input[@name='birth_date']");
    SelenideElement phoneNumber = $x(".//input[@name='phone_number']");
    SelenideElement dateStart = $x(".//input[@name='date_exit']");
    /* Информация о проекте */
    SelenideElement layoutForm = $x("//div[@data-name='layout_form']//input[1]");
    SelenideElement businessUnit = $x("//div[@data-name='business_unit_id']//input[1]");
    SelenideElement department = $x("//div[@data-name='department_name']//input[1]");
    SelenideElement projectCity = $x("//div[@data-name='hrpac_cities_name']//input[1]");
    SelenideElement groupProjects = $x("//div[@data-name='group_of_projects']//input[1]");
    SelenideElement position = $x("//div[@data-name='vacancy_names_name']//input[1]");
    SelenideElement lineManager = $x("//div[@data-name='manager_id']//input[1]");
    SelenideElement gradeEl = $x("//div[@data-name='grade']//input[1]");
    SelenideElement numberPlace = $x(".//input[@name='place_number']");
    SelenideElement addInfoText = $x("//div[@name='description']");
    SelenideElement dateEnd = $x(".//input[@name='date_end_contract']");

    public WorkPreparationModalWindow(String stage) {
        super(stage);
    }

    /**
     * Проверяем, что Заявка на выход сотрудника заполнена и вводим значения в обязательные для заполнения поля.
     *
     * @return this
     */

    @Step("Проверить, что поля предзаполнены данными из карточки кандидата и вакансии.")
    public WorkPreparationModalWindow checkEditOrder(VacancyModel vacancy, CandidateModel candidate, String grade, String phone) {
        lastName.shouldHave(value(candidate.getLast_name()));
        firstName.shouldHave(value(candidate.getFirst_name()));
        middleName.shouldHave(value(candidate.getMiddle_name()));
        birthDay.shouldHave(value(candidate.getBirth_date().toLocalDate().format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))));
        layoutForm.shouldNotHave(Condition.attributeMatching("value", ""));
        position.shouldHave(value(vacancy.getName()));
        lineManager.shouldNotHave(Condition.attributeMatching("value", ""));
        businessUnit.shouldNotHave(Condition.attributeMatching("value", ""));
        department.shouldNotHave(Condition.attributeMatching("value", ""));
        gradeEl.shouldHave(value(grade));
        return this;
    }

    @Step("Проверить, что поля предзаполнены данными из карточки кандидата и вакансии.")
    public WorkPreparationModalWindow checkEditOrder(VacancyModel vacancy, CandidateModel candidate, String grade) {
        sleep(2000);
        String phone = sql.getSQLCandidates().getValueCommunication(candidate.getId(), PHONE_NUMBER);
        checkEditOrder(vacancy, candidate, grade, phone);
        return this;
    }

    public WorkPreparationModalWindow selectValueWithInputField(String fieldName, String value) {
        new DropDownListField(fieldName).selectWithInput(value);
        return this;
    }

    public WorkPreparationModalWindow selectValueOfField(String fieldName, String value) {
        new DropDownListField(fieldName).select(value);
        return this;
    }

    public WorkPreparationModalWindow fillNumberPlace(String numberPl) {
        editText(numberPlace, numberPl);
        return this;
    }

    @Step("Проверить, что поля предзаполнены данными из карточки кандидата. Заполнение обязательных полей в Заявке на выход сотрудника")
    public WorkPreparationModalWindow fillEditOrder(String projectCityName, String gradeName, String groupProjName, String numberPl, String infoText) {
        selectValueWithInputField("Город", projectCityName);
        selectValueOfField("Проект", groupProjName);
        editText(numberPlace, numberPl);
        editText(addInfoText, infoText);
        selectValueOfField("Грейд", gradeName);
        return this;
    }

    public WorkPreparationModalWindow fillEditOrder(String projectCity, String grade) {
        return fillEditOrder(projectCity, grade, "Рынок", "1", "Кандидат тестовый");
    }

    @Step("Проверка заполненности всех полей в \"Заявка на выход сотрудника\"")
    public WorkPreparationModalWindow checkFullEditOrder() {
        $$x("//div[@aria-label='Заявка на выход нового сотрудника']//input[contains(@class,'el-input__inner')]")
                .asFixedIterable()
                .forEach(el -> el.shouldNotHave(Condition.attributeMatching("value", "")));
        $x("//div[@name='description']").shouldNotHave(Condition.attribute("innerText", ""));
        return this;
    }

    @Step("Заполнить поле \"Дополнительная информация\"")
    public WorkPreparationModalWindow fillAdditionalInfo(String value) {
        addInfoText.shouldBe(Condition.enabled).sendKeys(Keys.CONTROL + "a");
        addInfoText.sendKeys(Keys.BACK_SPACE);
        addInfoText.sendKeys(value);
        return this;
    }

    @Step("Установить значение \"Форма оформления\"")
    public WorkPreparationModalWindow setFormRegistration(String form) {
        new DropDownListField("Способ оформления").select(form);
        return this;
    }

    @Step("Установить значение \"Адрес получения\"")
    public WorkPreparationModalWindow setReceivingAddress(String address) {
        editText($(By.name("receiving_address_c")), address);
        return this;
    }

    @Step("Установить значение \"Дата окончания договора\" для [Договор ГПХ] и [Срочный договор]")
    public WorkPreparationModalWindow setContractEndDate(String date) {
        dateEnd.sendKeys(date);
        actions().sendKeys(Keys.ENTER).perform();
        return this;
    }

    @Step("Установить значение \"Дата выхода\"")
    public WorkPreparationModalWindow setDateStart(String date) {
        dateStart.click();
        dateStart.clear();
        dateStart.sendKeys(date);
        actions().sendKeys(Keys.ENTER).perform();
        return this;
    }

    @Step("Установить чек-бокс \"{nameCheckbox}\" в положение {checked}")
    public WorkPreparationModalWindow setCheckBox(String nameCheckbox, boolean checked) {
        SelenideElement checkbox = $x("//label[./span[normalize-space(text())='" + nameCheckbox + "']]/span[contains(@class,'el-checkbox__input')]");
        if (checked)
            if (checkbox.getAttribute("checked") == null)
                checkbox.click();
            else if (Objects.requireNonNull(checkbox.getAttribute("checked")).contains("checked"))
                checkbox.click();
        return this;
    }

    public CandidateViewPage clickCancel() {
        clickButton("Отмена");
        return new CandidateViewPage();
    }

    public SelectionStageCandidateTab.StageBlock clickTransfer() {
        clickButton("Перевести");
        $x("el-dialog").shouldNotBe(Condition.visible, Duration.ofSeconds(20));
        return page(SelectionStageCandidateTab.StageBlock.class);
    }

    public CandidateViewPage clickSave() {
        clickButton("Сохранить");
        $x("el-dialog").shouldNotBe(Condition.visible, Duration.ofSeconds(20));
        return new CandidateViewPage();
    }


    public WorkPreparationModalWindow deleteValueAllEditableFields() {
        clickTransfer();
        lastName.sendKeys(Keys.CONTROL + "a");
        lastName.sendKeys(Keys.BACK_SPACE);
        firstName.sendKeys(Keys.CONTROL + "a");
        firstName.sendKeys(Keys.BACK_SPACE);
        middleName.sendKeys(Keys.CONTROL + "a");
        middleName.sendKeys(Keys.BACK_SPACE);
        dateStart.sendKeys(Keys.CONTROL + "a");
        dateStart.sendKeys(Keys.BACK_SPACE);
        phoneNumber.sendKeys(Keys.CONTROL + "a");
        phoneNumber.sendKeys(Keys.BACK_SPACE);
        birthDay.sendKeys(Keys.CONTROL + "a");
        birthDay.sendKeys(Keys.BACK_SPACE);

        $x("//p[normalize-space(text())='Основные данные']").click();
        clickTransfer();
        assertThat(middleName.getCssValue("border")).as("Отчество").contains("rgb(252, 49, 30)");
        assertThat(firstName.getCssValue("border")).as("Имя").contains("rgb(252, 49, 30)");
        assertThat(lastName.getCssValue("border")).as("Фамилия").contains("rgb(252, 49, 30)");
        assertThat(dateStart.getCssValue("border")).as("Дата выхода").contains("rgb(252, 49, 30)");
        assertThat(birthDay.getCssValue("border")).as("Дата рождения").contains("rgb(252, 49, 30)");
        assertThat(groupProjects.getCssValue("border")).as("Проект").contains("rgb(252, 49, 30)");
        assertThat(dateEnd.getCssValue("border")).as("Дата окончания договора").contains("rgb(252, 49, 30)");
        assertThat(projectCity.getCssValue("border")).as("Город").contains("rgb(252, 49, 30)");
        //assertThat(addInfoText.getCssValue("border")).as("Дополнительная информация").contains("rgb(204, 14, 14)");
        return this;
    }

    public WorkPreparationModalWindow checkTextErrorDifferentDate() {
        setDateStart("10.10.2022");
        setContractEndDate("01.01.2022");
        $x("//input[@name='date_exit']/ancestor::div[@class='el-form-item__content']/div[@class='el-form-item__error']")
                .shouldBe(Condition.visible).shouldHave(text("Введен неверный диапазон дат"));
        $x("//input[@name='date_end_contract']/ancestor::div[@class='el-form-item__content']/div[@class='el-form-item__error']")
                .shouldBe(Condition.visible).shouldHave(text("Введен неверный диапазон дат"));
        return this;
    }

    public WorkPreparationModalWindow checkTextErrorWrongPhoneNumber() {
        phoneNumber.click();
        phoneNumber.clear();
        actions().sendKeys(phoneNumber, "123").sendKeys(Keys.ENTER).perform();
        $x("//input[@name='phone_number']/ancestor::div[@class='el-form-item__content']/div[@class='el-form-item__error']")
                .shouldHave(Condition.exactText("Номер должен содержать как минимум 7 цифр")).as("Ввод: меньше 7 цифр");
        phoneNumber.click();
        phoneNumber.clear();
        actions().sendKeys(phoneNumber, "***").sendKeys(Keys.ENTER).perform();
        assertThat(Objects.equals(phoneNumber.getValue(), "+")).as("Ввод: символы");
        phoneNumber.click();
        phoneNumber.clear();
        actions().sendKeys(phoneNumber, "aaaa").sendKeys(Keys.ENTER).perform();
        assertThat(phoneNumber.getValue().equals("+")).as("Ввод: буквы");
        phoneNumber.click();
        phoneNumber.clear();
        actions().sendKeys(phoneNumber, "12345678901234567890").sendKeys(Keys.ENTER).perform();
        assertThat(phoneNumber.getValue().equals("+123456789012345")).as("Ввод: буквы");
        return this;
    }
}
