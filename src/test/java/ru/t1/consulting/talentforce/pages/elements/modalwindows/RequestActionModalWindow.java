package ru.t1.consulting.talentforce.pages.elements.modalwindows;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.coordinations.RequestViewPage;
import ru.t1.consulting.talentforce.pages.elements.fields.DropDownListField;
import ru.t1.consulting.talentforce.pages.elements.fields.TextAreaField;

import java.time.Duration;
import java.util.Arrays;
import java.util.List;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;

public class RequestActionModalWindow extends ModalWindow {
    SelenideElement commentField = getSelf().$x(".//div[@name='comment']");

    public RequestActionModalWindow(String action) {
        super(action);
    }

    @Step("Проверить, что отобразился поп-ап \"{this.name}\"")
    public RequestActionModalWindow checkActionWindow() {
        checkVisible(true);
        step("Проверить отображение поля для ввода комментария", () -> commentField.shouldBe(visible));
        return this;
    }

    @Step("Проверить, что отобразился поле \"Согласующий\"")
    public RequestActionModalWindow checkCoordinatorField() {
        new DropDownListField(getSelf(), "Согласующий").getSelf().shouldBe(visible);
        return this;
    }

    @Step("Проверить обязательность заполнения поля \"Комментарий\"")
    public RequestActionModalWindow checkRequiredCommentField(String buttonName) {
        clickButton(buttonName);
        step("Проверить, что обязательные поля выделены красной рамкой", () ->
                commentField.shouldHave(Condition.cssValue("background-color", "rgba(255, 225, 222, 1)")));
        return this;
    }

    @Step("Проверить обязательность заполнения поля \"Кому\"")
    public RequestActionModalWindow checkRequiredCoordinatorField() {
        clickButton("Перенаправить");
        new DropDownListField(getSelf(), "Кому").getSelf().shouldHave(Condition.cssValue("background-color", "rgba(255, 225, 222, 1)"));
        return this;
    }

    @Step("Проверить обязательность заполнения полей \"От кого\" и \"Кому\"")
    public RequestActionModalWindow checkRequiredFromToFields() {
        clickButton("Перенаправить");
        new DropDownListField(getSelf(), "От кого").getSelf().shouldHave(Condition.cssValue("background-color", "rgba(255, 225, 222, 1)"));
        new DropDownListField(getSelf(), "Кому").getSelf().shouldHave(Condition.cssValue("background-color", "rgba(255, 225, 222, 1)"));
        return this;
    }

    @Step("Проверить значения дропдауна \"От кого\"")
    public RequestActionModalWindow checkOptionFromField(UserModel... users) {
        List<String> userList = Arrays.stream(users)
                .map(user -> user.getLast_name() + " " + user.getFirst_name())
                .toList();
        new DropDownListField(getSelf(), "От кого").checkValues(userList);
        return this;
    }

    @Step("Выбрать согласующего")
    public RequestActionModalWindow setCoordinator(String coordinator) {
        new DropDownListField(getSelf(), "Согласующий").selectWithInput(coordinator);
        return this;
    }

    @Step("Нажать на кнопку \"Ок\"")
    public String clickOK() {
        Selenide.sleep(1000);
        clickButton("Ок");
        String timeLastComment = getTimeNow();
        checkVisible(false);
        return timeLastComment;
    }

    @Step("Отменить согласование")
    public RequestViewPage cancelCoordination() {
        Selenide.sleep(1000);
        clickButton("Отменить согласование");
        return page(RequestViewPage.class);
    }

    @Step("Перенаправить согласование на {redirectUser.last_name} {redirectUser.first_name}")
    public RequestActionModalWindow chooseRedirectUser(UserModel redirectUser) {
        new DropDownListField("Кому").selectWithInput(redirectUser.getLast_name() + " " + redirectUser.getFirst_name());
        Selenide.sleep(1000);
        return this;
    }

    @Step("Перенаправить от другого лица согласование на {redirectUser.last_name} {redirectUser.first_name}")
    public RequestActionModalWindow chooseRedirectFromAnotherUser(UserModel userFrom, UserModel redirectUser) {
        String from = userFrom.getLast_name() + " " + userFrom.getFirst_name();
        String redirect = redirectUser.getLast_name() + " " + redirectUser.getFirst_name();
        new DropDownListField("От кого").selectWithInput(from);
        new DropDownListField("Кому").selectWithInput(redirect);
        Selenide.sleep(1000);
        return this;
    }

    @Step("Ввести комментарий и нажать на кнопку \"Ок\"")
    public String fillCommentAndClickButton(String comment, String buttonName) {
        new TextAreaField("Комментарий").inputText(comment);
        Selenide.sleep(1000);
        RegularButton.byText(buttonName, getSelf()).click();
        String timeLastComment = getTimeNow();
        getSelf().shouldBe(not(visible), Duration.ofSeconds(20));
        return timeLastComment;
    }

    @Step("Нажать на кнопку \"Отмена\"")
    public RequestViewPage clickCancel() {
        clickButton("Отмена");
        checkVisible(false);
        return page(RequestViewPage.class);
    }
}
