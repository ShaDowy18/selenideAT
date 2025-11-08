package ru.t1.consulting.talentforce.pages.elements.blocks;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.elements.Element;

import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;


public class RequestCard extends Element {
    public RequestCard(SelenideElement self) {
        super(self);
    }

    public RequestCard(String vacancyId) {
        super($x("//div[@class='application' and .//a[contains(@href, '" + vacancyId + "')]]"));
    }

    public RequestCard(int number) {
        super($x("//div[@class='vacancy'][" + number + "]"));
    }

    @Step("Проверить, что наименование вакансии: {value}")
    public RequestCard checkRequestName(String value) {
        getSelf().$x(".//h3[@class='header__title-text primary']").shouldHave(Condition.exactText(value));
        return this;
    }

    @Step("Проверить, что статус вакансии: {status}")
    public RequestCard checkRequestStatus(String status) {
        getSelf().$x(".//span[contains(@class,'tag el-tag el-tag--big')][1]").shouldHave(Condition.exactText(status));
        return this;
    }

    @Step("Проверить, что срок согласования: {value}")
    public RequestCard checkRequestTerm(String value) {
        getSelf().$x(".//span[contains(@class,'el-tag--light tag')][1]").shouldBe(visible).shouldHave(Condition.text(value));
        return this;
    }


    @Step("Проверить, что причина открытия позиции: {reason}")
    public RequestCard checkRequestReason(String reason) {
        getSelf().$x(".//span[contains(@class,'tag el-tag el-tag--big')][2]").shouldHave(Condition.text(reason));
        return this;
    }

    @Step("Проверить, что значение поля \"Рекрутер\": {recruiter}")
    public RequestCard checkRecruiter(String recruiter) {
        getSelf().$x(".//p[contains(.,'Рекрутер')][1]/following::p[1]").shouldHave(Condition.text(recruiter));
        return this;
    }

    @Step("Проверить, что значение поля \"Количество\"(число позиций): {openPosition}")
    public RequestCard checkRequestOpenPositions(int openPosition) {
        getSelf().$x(".//p[contains(.,'Количество')][1]/following::p[1]").shouldHave(Condition.text(openPosition + " чел."));
        return this;
    }

    public RequestCard checkRequestProjectDirector(UserModel projectDirector) {
        step("Проверить, что значение поля \"Директор проекта/Руководитель проекта\": " + projectDirector.getFirst_name() + " " + projectDirector.getLast_name(), () ->
                getSelf().$x(".//p[contains(.,'Директор проекта')][1]/following::p[1]")
                        .shouldHave(Condition.text(projectDirector.getFirst_name())).shouldHave(Condition.text(projectDirector.getLast_name())));
        return this;
    }

    @Step("Проверить, что значение поля \"Бизнес Юнит\": {businessUnit}")
    public RequestCard checkRequestBusinessUnit(String businessUnit) {
        getSelf().$x(".//p[contains(.,'Бизнес Юнит')][1]/following::p[1]").shouldHave(Condition.text(businessUnit));
        return this;
    }

    @Step("Проверить, что отображается progress-bar согласования заявки")
    public RequestCard checkRequestProgressBar() {
        getSelf().$x(".//div[@class='el-progress-bar__outer']").shouldBe(Condition.visible);
        return this;
    }

}
