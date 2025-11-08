package ru.t1.consulting.talentforce.pages.elements.tabs;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import com.sun.jna.platform.win32.Netapi32Util;
import io.qameta.allure.Step;
import org.assertj.core.api.Assertions;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Id(value = "pane-comments")
@Title(name = "Комментарии")
public class CommentTab extends Element {

    SelenideElement textAreaField = getSelf().$x(".//div[contains(@class,'textarea')]");
    SelenideElement toRecruiterSwitcher = getSelf().$x(".//div[@role='switch']");
    SelenideElement lastComment = $x("//div[@class='comments__list'][1]");
    SelenideElement actionLastComment = lastComment.$x(".//div[contains(@class,'message__text-actionmenu')]");
    SelenideElement loadingMask = $x("//div[@class='tab__loading']");
    SelenideElement sendCommentButton = $x("//button[contains(@class,'message__area-button')]");
    SelenideElement editCommentButton = $x("//ul[@x-placement]//p[normalize-space()='Редактировать']");
    SelenideElement deleteCommentButton = $x("//ul[@x-placement]//p[normalize-space()='Удалить']");
    SelenideElement activeTooltip = $x("//div[@aria-hidden='false' and @role='tooltip']");


    public CommentTab() {
        super($x("//div[@id='pane-comments']"));
    }

    @Step("Проверить отображение вкладки")
    public CommentTab checkCommentTab() {
        $x("//div[@class='comment-tab']").shouldBe(visible);
        return this;
    }

    @Step("Проверить присутствие комментариев")
    public CommentTab checkExistComments(boolean expectedExist) {
        if (expectedExist)
            getSelf().$$x(".//div[@class='comments__list']").shouldBe(CollectionCondition.sizeGreaterThan(0));
        else
            getSelf().$x(".//div[@class='alert alert--info']").shouldHave(text("Комментариев еще нет"));
        return this;
    }

    @Step("Проверить отображение поля для ввода комментария")
    public CommentTab checkCommentField() {
        textAreaField.shouldBe(visible).$x("./p")
                .shouldHave(attribute("data-placeholder", "Введите текст комментария. С помощью символа @ можно упомянуть пользователя"));
        return this;
    }

    @Step("Проверить отображение кнопки отправки комментария")
    public CommentTab checkSendButton() {
        sendCommentButton.shouldBe(visible, enabled);
        return this;
    }

    @Step("Ввести текст комментария")
    public CommentTab inputComment(String comment) {
        textAreaField.setValue(comment);
        Selenide.sleep(1000);
        return this;
    }

    @Step("Ввести текст комментария без очистки поля")
    public CommentTab inputCommentWithoutClear(String comment) {
        textAreaField.sendKeys(comment);
        Selenide.sleep(1000);
        return this;
    }

    @Step("Ввести ФИО упомянутого пользователя")
    public CommentTab inputMentionUser(UserModel user) {
        textAreaField.setValue("@" + user.getLast_name());
        textAreaField.sendKeys(Keys.DELETE);
        Selenide.sleep(3000);
        return this;
    }

    @Step("Проверить отображение свитчера \"Виден только рекрутерам\"")
    public void checkVisibleSwitcherToRecruiter() {
        toRecruiterSwitcher.shouldBe(visible, enabled);
    }

    @Step("Установить свитчер \"Виден только рекрутерам\"")
    public void setSwitcherToRecruiter(boolean toRecruiter) {
        if (toRecruiter && !Objects.requireNonNull(toRecruiterSwitcher.getAttribute("class")).contains("is-checked"))
            toRecruiterSwitcher.click();
        if (!toRecruiter && Objects.requireNonNull(toRecruiterSwitcher.getAttribute("class")).contains("is-checked")) {
            toRecruiterSwitcher.click();
        }
    }

    @Step("Нажать на кнопку \"Отправить\"")
    public CommentTab sendComment() {
        sendCommentButton.click();
        return this;
    }

    @Step("Проверить валидацию поля для ввода комментария")
    public CommentTab checkValidationCommentField() {
        Assertions.assertThat(textAreaField.$x("./p").getDomProperty("dataset")
                .contains("Введите текст комментария. С помощью символа @ можно упомянуть пользователя")).isTrue();
        textAreaField.shouldHave(cssValue("background-color", "rgba(255, 225, 222, 1)"));
        return this;
    }

    @Step("Добавить комментарий")
    public CommentTab addComment(String comment, boolean toRecruiter) {
        inputComment(comment);
        setSwitcherToRecruiter(toRecruiter);
        sendComment();
        loadingMask.shouldNotBe(Condition.visible);
        return this;
    }

    @Step("Добавить комментарий с упоминанием пользователя")
    public CommentTab addCommentWithMentionUser(UserModel user, String comment, boolean toRecruiter) {
        String fieldValue = "//span[contains(@id, '%s')]";
        SelenideElement mentionedUserValue = $x(String.format(fieldValue, user.getId()));
        inputMentionUser(user);
        mentionedUserValue.click();
        inputCommentWithoutClear(comment);
        setSwitcherToRecruiter(toRecruiter);
        sendComment();
        loadingMask.shouldNotBe(Condition.visible);
        return this;
    }

    @Step("Проверить отображение последнего комментария")
    public CommentTab checkLastComment(UserModel user, boolean toRecruiter, String comment, String date) {
        checkLastComment(user, toRecruiter, comment, date, true);
        return this;
    }

    @Step("Проверить отображение последнего комментария")
    public CommentTab checkLastComment(UserModel user, boolean toRecruiter, String comment, String date, boolean expectedEdit) {
        step("Аватар пользователя", () -> lastComment.$x(".//div[contains(@class,'avatar')]").shouldBe(visible).hover());
        step("Имя пользователя", () -> activeTooltip.shouldBe(visible).shouldHave(text(user.getLast_name())));
        step("Текст комментария", () -> lastComment.$x(".//div[@class='message-text']").shouldHave(Condition.text(comment)));
        step("Информация комментария", () -> {
            SelenideElement messageInfo = lastComment.$x(".//div[@class='message__info']").shouldBe(Condition.visible)
                    .shouldHave(partialText(date))
                    .shouldHave(text(user.getLast_name() + " " + user.getFirst_name() + " (" + user.getUser_name() + ") | "));
            if (toRecruiter) messageInfo.shouldHave(text("Виден только рекрутерам"));
        });
//        step("Иконка редактирования", () -> actionLastComment.shouldBe(expectedEdit ? visible : not(visible)));
        return this;
    }

    @Step("Проверить отображения записи о переводе кандидата на этап отказ")
    public void checkRejectionComment(UserModel user, VacancyModel vacancy, final String failureCategory, String failureReason, String date) {
        lastComment.$x(".//span[contains(@class,'el-avatar')]").shouldBe(visible).hover();
        step("Имя пользователя", () -> activeTooltip.shouldBe(visible).shouldHave(text(user.getLast_name())));
        step("Информация комментария", () ->
                lastComment.$x(".//div[@class='message__info']").shouldBe(Condition.visible)
                        .shouldHave(text(date))
                        .shouldHave(text(user.getLast_name() + " " + user.getFirst_name() + " (" + user.getFirst_name() + ") | ")));
        step("Текст комментария", () -> {
            lastComment.$x(".//div[@class='message-text']").$x(".//p[contains(text(), 'Вакансия')]/b[1]").shouldHave(Condition.text(vacancy.getName()));
            lastComment.$x(".//div[@class='message-text']").$x(".//p[contains(text(), 'Причина отказа: ')]/b[1]").shouldHave(text(failureCategory));
            lastComment.$x(".//div[@class='message-text']").$x(".//p[contains(text(), 'Причина отказа: ')]/b[2]").shouldHave(text(failureReason));
        });
    }

    @Step("Проверить количество отображаемых комментариев")
    public CommentTab checkCommentCount(int count) {
        $$x(".//div[@class='comments__list']/div").shouldHave(CollectionCondition.size(count));
        return this;
    }

    @Step("Изменить последний комментарий")
    public CommentTab editLastComment(String comment, boolean toRecruiter) {
        actionLastComment.click();
        editCommentButton.click();
        inputComment(comment);
        setSwitcherToRecruiter(toRecruiter);
        sendCommentButton.click();
        loadingMask.shouldNotBe(Condition.visible);
        return this;
    }

    @Step("Удаление последнего комментария")
    public CommentTab deleteLastComment() {
        actionLastComment.click();
        deleteCommentButton.click();
        new ModalWindow("Удалить комментарий")
                .checkText("Вы действительно хотите удалить этот комментарий?")
                .clickOk();
        return this;
    }

    @Step("Проверка отображения комментария с текстом")
    public CommentTab checkCommentVisible(String textComment, boolean expectedVisible) {
        $x("//div[@class='message-text' and contains(.,'" + textComment + "')]")
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Проверка наличия комментария в базе данных")
    public CommentTab checkCommentExistsInDB(CandidateModel candidate, UserModel user, UserModel mentionedUser, String comment) {
        boolean commentExists = sql.getSQLComments().checkCommentFromCandidate(candidate.getId(), user.getId(),mentionedUser.getLast_name() + " " + mentionedUser.getFirst_name(),
                mentionedUser.getId(), " " + comment);
        assertTrue(commentExists,"Комментарий отсутствует в базе данных для кандидата: " + candidate.getId());
        return this;
    }

    @Step("Проверить сортировку комментариев")
    public CommentTab checkSortingComments(List<String> listOfCommentFromDB) {
        List<String> actualCommentIds = $$x("//div[@class='comments__list']//div[contains(@class, 'comment_id_')]")
                .asFixedIterable()
                .stream()
                .map(element -> {
                    String classAttribute = element.getAttribute("class");
                    return classAttribute.replaceAll(".*comment_id_([a-f0-9-]+).*", "$1");
                })
                .collect(Collectors.toList());
        System.out.println("Фактические комментарии на странице: " + actualCommentIds);
        System.out.println("Ожидаемые комментарии из БД: " + listOfCommentFromDB);
        assertThat(actualCommentIds)
                .as("Порядок комментариев на странице должен соответствовать порядку из БД (сортировка по дате создания)")
                .isEqualTo(listOfCommentFromDB);
        return this;
    }
}
