package ru.t1.consulting.talentforce.pages.elements.modalwindows;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.pages.administrationPanel.References.StageTemplatesEditViewPage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;

import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Condition.*;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.fields.Field.FieldType.DROPDOWN_WITHOUT_INPUT;

public class SettingUpStageModalWindow extends ModalWindow {

    SelenideElement switcherSLA = getSelf().$x(".//div[@role='switch']");
    SelenideElement inputTimeSLA = getSelf().$(By.xpath(".//input[@role='spinbutton']"));
    SelenideElement buttonMinus = getSelf().$x(".//span[contains(@class,'decrease')]");
    SelenideElement buttonPlus = getSelf().$x(".//span[contains(@class,'increase')]");
    ElementsCollection responsibleParentElementList = getSelf().$$x(".//div[@class='settings-form__row']");

    public SettingUpStageModalWindow() {
        super("Настройка этапа подбора");
    }

    /**
     * Проверить значения "по дефолту"
     */
    public void checkDefaultValue() {
        checkSwitcherSLA(false);
        checkTimeToCompleteStage(false);
        checkResponsible(false, 1);
        checkEmailTemplate(false, 1);
    }

    @Step("Проверить видимость поп-апа \"Настройка этапа подбора\"")
    public SettingUpStageModalWindow checkPopUp() {
        getSelf().shouldBe(Condition.visible);
        return this;
    }

    @Step("Проверить положение свитчера \"Ограничение времени на этапе\"")
    public SettingUpStageModalWindow checkSwitcherSLA(boolean expectedPosition) {
        switcherSLA.shouldBe(expectedPosition ? checked : not(checked));
        return this;
    }

    public void setSwitcherSLA(boolean position) {
        step("Перевести свитчер \"Ограничение времени на этапе\" в положение " + position, () -> {
            if (position && !Objects.requireNonNull(switcherSLA.getAttribute("class")).contains("is-checked"))
                this.switcherSLA.click();
            if (!position && Objects.requireNonNull(switcherSLA.getAttribute("class")).contains("is-checked"))
                this.switcherSLA.click();
        });
    }

    @Step("Проверить значение поля \"Время на прохождение этапа (рабочие дни)\"")
    public SettingUpStageModalWindow checkTimeToCompleteStage(int days) {
        inputTimeSLA.shouldHave(value(String.valueOf(days)));
        return this;
    }

    @Step("Проверить отображение поля \"Время на прохождение этапа (рабочие дни)\"")
    public void checkTimeToCompleteStage(boolean expectedVisibility) {
        inputTimeSLA.shouldBe(expectedVisibility ? visible : not(visible));
    }

    @Step("Ввести значение поля \"Время на прохождение этапа (рабочие дни)\"")
    public SettingUpStageModalWindow inputTimeToCompleteStage(int days) {
        inputTimeSLA.clear();
        inputTimeSLA.sendKeys(String.valueOf(days));
        inputTimeSLA.sendKeys(Keys.ENTER);
        return this;
    }

    public SettingUpStageModalWindow decreaseTimeToComplete(int days) {
        int currentValue = Integer.parseInt(Objects.requireNonNull(inputTimeSLA.getValue()));
        step("Кликнуть на пиктограмму знака [-] (минус) " + days + " раз", () -> {
            for (int i = 0; i < days; i++) buttonMinus.shouldBe(clickable).click();
            step("Значение поля \"Время на прохождение этапа (рабочие дни)\" уменьшено на " + days, () ->
                    inputTimeSLA.shouldHave(value(String.valueOf(currentValue - days))));
        });

        return this;
    }

    public SettingUpStageModalWindow increaseTimeToComplete(int days) {
        step("Кликнуть на пиктограмму знака [+] (плюс) " + days + " раз", () -> {
            int currentValue = Integer.parseInt(Objects.requireNonNull(inputTimeSLA.getValue()));
            for (int i = 0; i < days; i++) buttonPlus.shouldBe(clickable).click();
            step("Значение поля \"Время на прохождение этапа (рабочие дни)\" увеличено на " + days, () ->
                    inputTimeSLA.shouldHave(value(String.valueOf(currentValue + days))));
        });
        return this;
    }

    public SettingUpStageModalWindow checkResponsible(List<ResponsibleUser> responsibleUserList, int index) {
        DropDownListField dropDownField = new DropDownListField(responsibleParentElementList.get(index - 1), "Ответственный", DROPDOWN_WITHOUT_INPUT);
        step("Проверить отображение поля \"Ответственный\"",
                () -> dropDownField.checkValues(responsibleUserList.stream().map(ResponsibleUser::getName).toList()));
        return this;
    }

    public SettingUpStageModalWindow checkResponsible(boolean expectedVisibility, int index) {
        new DropDownListField(responsibleParentElementList.get(index - 1), "Ответственный", DROPDOWN_WITHOUT_INPUT)
                .checkVisible(expectedVisibility);
        return this;
    }

    public SettingUpStageModalWindow checkResponsible(ResponsibleUser responsibleUser, int index) {
        new DropDownListField(responsibleParentElementList.get(index - 1), "Ответственный", DROPDOWN_WITHOUT_INPUT)
                .checkCurrentValue(responsibleUser.getName());
        return this;
    }

    public SettingUpStageModalWindow checkEmailTemplate(List<String> emailTemplateList, int index) {
        DropDownListField dropDownField = new DropDownListField(responsibleParentElementList.get(index - 1), "Шаблон письма", DROPDOWN_WITHOUT_INPUT);
        step("Проверить отображение поля \"Шаблон письма\"",
                () -> dropDownField.checkValues(emailTemplateList));
        return this;
    }

    public SettingUpStageModalWindow checkEmailTemplate(boolean expectedVisibility, int index) {
        new DropDownListField(responsibleParentElementList.get(index - 1), "Шаблон письма", DROPDOWN_WITHOUT_INPUT)
                .checkVisible(expectedVisibility);
        return this;
    }

    public SettingUpStageModalWindow checkEmailTemplate(String template, int index) {
        new DropDownListField(responsibleParentElementList.get(index - 1), "Шаблон письма", DROPDOWN_WITHOUT_INPUT)
                .checkCurrentValue(template);
        return this;
    }

    public void checkAddResponsibleButton(boolean expectedVisible) {
        RegularButton.byText("Добавить ответственного").checkVisible(expectedVisible);
    }

    public SettingUpStageModalWindow clickAddResponsibleButton() {
        RegularButton.byText("Добавить ответственного", getSelf()).click();
        return this;
    }

    /**
     * Выбрать значение из выпадающего списка Ответственный
     */
    public SettingUpStageModalWindow selectResponsible(ResponsibleUser user, int index) {
        new DropDownListField(responsibleParentElementList.get(index - 1), "Ответственный", DROPDOWN_WITHOUT_INPUT)
                .select(user.getName());
        return this;
    }

    /**
     * Выбрать значение из выпадающего списка Шаблон письма
     */
    public SettingUpStageModalWindow selectEmailTemplate(String template, int index) {
        new DropDownListField(responsibleParentElementList.get(index - 1), "Шаблон письма", DROPDOWN_WITHOUT_INPUT)
                .select(template);
        return this;
    }

    public void checkDeleteResponsibleButton(boolean expectedVisibility) {
        String visibility = expectedVisibility ? "" : "НЕ";
        step("у всех ответственных " + visibility + " отображены кнопки удаления (мусорная корзина)", () ->
                responsibleParentElementList.asFixedIterable()
                        .stream()
                        .forEach(elem -> elem.$x(".//div[@class='settings-form__delete']")
                                .shouldBe(expectedVisibility ? clickable : not(visible)))
        );
    }

    public SettingUpStageModalWindow deleteResponsible(int index) {
        step("Кликнуть по кнопке удаления для " + index + "-ого(его) ответственного", () ->
                responsibleParentElementList.get(index - 1)
                        .$x(".//div[@class='settings-form__delete']")
                        .click()
        );
        return this;
    }

    @Step("Сохранить изменения")
    public StageTemplatesEditViewPage save() {
        clickButton("Применить");
        step("поп-ап закрыт", () -> getSelf().shouldBe(not(visible)));
        return new StageTemplatesEditViewPage();
    }

    @Step("Отменить изменения")
    public StageTemplatesEditViewPage cancel() {
        clickButton("Отменить");
        step("поп-ап закрыт", () -> getSelf().shouldBe(not(visible)));
        return new StageTemplatesEditViewPage();
    }

    @Getter
    public enum ResponsibleUser {
        DIRECTOR("Директор БЮ/Зам. директора БЮ", "user_id1_c"),
        PROJECT_DIRECTOR("Директор проекта/Руководитель проекта", "user_id_c"),
        LINE_MANAGER("Линейный руководитель", "line_manager_id"),
        RECRUITER("Рекрутер", "assigned_user_id"),
        AUTHOR("Автор", "created_by");

        private final String name;
        private final String dbValue;

        ResponsibleUser(String name, String dbValue) {
            this.name = name;
            this.dbValue = dbValue;
        }
    }
}
