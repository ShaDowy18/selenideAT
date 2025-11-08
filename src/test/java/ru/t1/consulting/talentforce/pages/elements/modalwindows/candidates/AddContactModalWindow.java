package ru.t1.consulting.talentforce.pages.elements.modalwindows.candidates;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.InputField;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;

public class AddContactModalWindow extends ModalWindow {

    ElementsCollection contacts = getSelf().$$x(".//div[@class='middle flex-row']");
    SelenideElement lastContact = getSelf().$x(".//div[@class='middle flex-row'][last()]");

    public AddContactModalWindow() {
        super("Добавить контакт");
    } //Изменить название окна на "Контактная информация" после того как поправят

    @Step("Проверить, что отображаются элементы  поп-ап окна \"Средства связи\"")
    public AddContactModalWindow checkContactsWindow() {
        checkVisible(true);
        getSelf().$x(".//span[@class='stringText']").shouldBe(visible)
                .shouldHave(text("Добавьте или измените средства связи кандидата"));
        for (SelenideElement contact : contacts) {
            contact.$x(".//input[@placeholder='Выберите']").shouldBe(visible, enabled);
            contact.$x(".//div[contains(@class,'el-form-item')]//input").shouldBe(visible, enabled);
            contact.$x(".//button").shouldBe(visible, enabled);
        }
        checkButtonClickable("Добавить контакт", true)
                .checkButtonClickable("Готово", true)
                .checkButtonClickable("Отменить", true);
        return this;
    }

    public AddContactModalWindow clickAddNewContact() {
        int countContacts = contacts.size();
        clickButton("Добавить контакт");
        step("Проверить, что добавлены поля для ввода значений нового средства связи c типом \"Телефон\" (по умолчанию)", () -> {
            contacts.shouldHave(CollectionCondition.size(countContacts + 1));
            $x("//div[@class='middle flex-row'][last()]//input[@placeholder='Выберите']").shouldHave(value("Телефон"));
        });
        return this;
    }

    public AddContactModalWindow clickButtonReady() {
        clickButton("Готово");
        return this;
    }

    @Step("Добавить новый контакта с типом {nameCommunication}")
    public AddContactModalWindow addNewContactWithoutValue(String contact) {
        new DropDownListField(lastContact.$x(".//input[@placeholder='Выберите']")).select(contact);
        return this;
    }

    @Step("Добавить нового контакта с типом {nameCommunication} и значением {value}")
    public AddContactModalWindow addNewContact(MeansOfCommunication contact, String value) {
        new DropDownListField(lastContact.$x(".//input[@placeholder='Выберите']")).select(contact.getValue());
        new InputField(lastContact.$x(".//div[contains(@class,'el-form-item')]//input")).input(value);
        lastContact.click();
        return this;
    }

    @Step("Удалить средство связи со значением {value}")
    public AddContactModalWindow deleteCommunication(String value) {
        int countCommunications = contacts.size();
        $$x("//div[contains(@class,'el-form-item')]//input").find(Condition.value(value))
                .$x(".//ancestor::div[@class='middle flex-row']").$x(".//button").click();
        contacts.shouldHave(CollectionCondition.size(countCommunications - 1));
        return this;
    }

    @Step("Проверить валидацию пустого поля при добавлении/изменении средства связи (подсвечивается красным)")
    public AddContactModalWindow checkEmptyError() {
        $x("//*[normalize-space(text())='Средства Связи']").click(); //убрать рамку активности поля (после удаления значения)
        lastContact.$x(".//div[contains(@class,'el-form-item')]//input")
                .shouldHave(cssValue("background-color", "rgba(255, 225, 222, 1)"))
                .shouldHave(cssValue("border-top-color", "rgba(252, 49, 30, 1)"));
        return this;
    }

    @Step("Ввести значение {value} в поле последнего контакта")
    public AddContactModalWindow inputValueCommunication(String value) {
        new InputField(lastContact.$x(".//div[contains(@class,'el-form-item')]//input")).input(value);
        return this;
    }

    @Step("Проверить отображение ошибки поля при добавлении/изменении средства связи")
    public void checkLabelCommunicationInputError(String textError) {
        $x("(//div[@class='el-form-item__error'])[last()]").shouldBe(enabled, visible).shouldHave(Condition.exactText(textError));
    }

    //todo временное решение, для проверки валидации полей (т.к. можно закрыть попап даже когда некорректно введено значение контакта)
    public AddContactModalWindow checkValidation() {
        getSelf().$x(".//h4").click();
        return this;
    }


}
