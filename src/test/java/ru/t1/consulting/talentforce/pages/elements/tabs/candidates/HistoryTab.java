package ru.t1.consulting.talentforce.pages.elements.tabs.candidates;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebElementCondition;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.Element;

import static com.codeborne.selenide.Condition.partialText;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;

public class HistoryTab extends Element {

    public HistoryTab() {
        super($x("//div[@id='pane-audit']"));
    }

    @Step("Проверить отображение даты внесения изменений")
    public HistoryTab checkDateOFEditing(String date) {
        getSelf().$x(".//div[@class='time']").shouldBe(visible)
                .shouldHave(text(date));
        return this;
    }

    @Step("Проверить пользователя в записи истории")
    public void checkUser(UserModel user, SelenideElement parent) {
        parent.$x(".//*[@class='message-header__author']")
                .shouldHave(Condition.text(user.getLast_name()))
                .shouldHave(Condition.text(user.getFirst_name()));
    }

    @Step("Проверить время создания записи в истории")
    public void checkTime(SelenideElement parent) {
        parent.$x(".//*[@class='message-header__time']").shouldBe(visible);
    }

    @Step("Проверить отображение записи прикрепления кандидата к вакансии")
    public void checkRecordAttachingToVacancy(CandidateModel candidate, VacancyModel vacancy) {
        SelenideElement record = $x("//div[@class='s-history' and .//*[contains(text(),'прикреплен к вакансии')]]");
        UserModel user = sql.getSQLUsers().getUserById(candidate.getCreated_by());
        checkUser(user, record);
        checkTime(record);
        step("- текст \"Кандидат был прикреплен к вакансии <наименование вакансии>,<ключевые навыки вакансии>,<проект>\"", () ->
                record.$x(".//*[@class='message-text']")
                        .shouldHave(text("Кандидат был прикреплен к вакансии '" + vacancy.getName() + "'"))
        );
    }

    @Step("Проверить отображение записи перевода кандидата на этап")
    public void checkRecordTransferToStage(UserModel user, VacancyModel vacancy, String stage) {
        SelenideElement record = $x("//div[@class='s-history' and .//*[contains(text(),'был переведён')]]");
        checkUser(user, record);
        checkTime(record);
        step("- текст \"Кандидат был переведён на этап <наименование этапа> Вакансия: <наименование вакансии>\"", () ->
                record.$x(".//*[@class='message-text']")
                        .shouldHave(text("Кандидат был переведён на этап '" + stage + "' Вакансия: '" + vacancy.getName() + "'"))
        );

    }

    @Step("Проверить отображение записи открепления кандидата от вакансии")
    public void checkRecordDetachingCandidateFromVacancy(UserModel user, VacancyModel vacancy) {
        SelenideElement record = $x("//div[@class='s-history' and .//*[contains(text(),'был откреплен')]]");
        checkUser(user, record);
        checkTime(record);
        step("- текст \"Кандидат был откреплен от вакансии <наименование вакансии>,<ключевые навыки вакансии>,<проект>\"", () ->
                record.$x(".//*[@class='message-text']").shouldHave(text("Кандидат был откреплен от вакансии '" + vacancy.getName() + "', "
                        + sql.getSQLVacancies().getListKeySkillOnVacancy(vacancy.getId()).get(0)))
        );
    }

    @Step("Проверить отображение записи о решении согласующего перенаправить согласование")
    public void checkRedirectRequestRecord(UserModel user, UserModel redirectUser, String commentText) {
        SelenideElement record = $x("//div[@class='s-history' and .//*[contains(text(),'Перенаправлено')]]");
        checkUser(user, record);
        checkTime(record);
        record.$x(".//*[@class='message-text']")
                .shouldHave(partialText("Перенаправлено на " +
                        redirectUser.getLast_name() + " " + redirectUser.getFirst_name() +
                        "\n" + commentText));
    }

    @Step("Проверить отображение записи о согласовании")
    public void checkApproveRequestRecord(UserModel user, String commentText) {
        SelenideElement record = $x("//div[@class='s-history' and .//*[contains(text(),'Согласовано')]]");
        checkUser(user, record);
        checkTime(record);
        record.$x(".//*[@class='message-text']")
                .shouldHave(partialText("Согласовано" +
                        "\n" + commentText));
    }

    @Step("Проверить отображение записи о решении согласующего перенаправить согласование")
    public void checkRedirectRequestRecord(UserModel user, UserModel fromUser, UserModel redirectUser, String commentText) {
        SelenideElement record = $x("//div[@class='s-history' and .//*[contains(text(),'Перенаправлено')]]");
        checkUser(user, record);
        checkTime(record);
        record.$x(".//*[@class='message-text']")
                .shouldHave(partialText("Перенаправлено от " +
                        fromUser.getLast_name() + " " + fromUser.getFirst_name() + " на " +
                        redirectUser.getLast_name() + " " + redirectUser.getFirst_name() +
                        "\n" + commentText));
    }

    @Step("Проверить корректное отображение записи {field} в истории пользователя")
    public void checkUserHistoryRecord(UserModel user, String field) {
        checkUserHistoryRecord(user, field, null, null, false);
    }

    @Step("Проверить корректное отображение записи {field} в истории пользователя")
    public void checkUserHistoryRecord(UserModel user, String field, String oldValue, Boolean isDelete) {
        checkUserHistoryRecord(user, field, oldValue, null, isDelete);
    }

    @Step("Проверить корректное отображение записи {field} в истории пользователя")
    public void checkUserHistoryRecord(UserModel user, String field, String oldValue, String newValue) {
        checkUserHistoryRecord(user, field, oldValue, newValue, false);
    }

    @Step("Проверить корректное отображение записи {field} в истории пользователя")
    private void checkUserHistoryRecord(UserModel user, String field, String oldValue, String newValue, Boolean isDelete) {
        SelenideElement record = $x("//div[@class='s-history' and .//*[contains(text(),'" + field + "')]]");
        checkUser(user, record);
        checkTime(record);

        oldValue = (oldValue == null || oldValue.isBlank()) ? "--" : oldValue;
        newValue = (newValue == null || newValue.isBlank()) ? "--" : newValue;
        WebElementCondition condition;

        if (isDelete)
            condition = text("Удалена " + field + " - " + oldValue);
        else
            switch (field) {
                case "пароль" -> condition = text("Обновлено значение поля " + field);
                case "Тип пользователя" ->
                        condition = text("Обновлено значение поля " + field + " с " + oldValue + " на " + newValue);
                default -> condition = text("Обновлено значение поля " + field + " c " + oldValue + " на " + newValue);
            }

        record.$x(".//*[@class='message-text']").shouldHave(condition);
    }
}
