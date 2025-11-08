package ru.t1.consulting.talentforce.pages.candidates.duplication;

import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.components.shadow.ShadowBreadCrumbs;
import ru.t1.consulting.talentforce.pages.components.shadow.ShadowButton;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;


/**
 * Класс для работы со страницей найденных дублей
 */
@Title(name = "Сравнить дубли")
@Page(url = "candidates/{0}/compare/{1}")
public class ComparingDuplicatesPage extends BasePage {

    @Getter
    ShadowBreadCrumbs header = ShadowBreadCrumbs.onPage();
    ComparingBlock block = ComparingBlock.create();
    @Getter
    ShadowButton compareLaterButton = ShadowButton.byText("Сохранить и сравнить позже");
    ShadowButton differentCandidatesButton = ShadowButton.byText("Это разные кандидаты");
    ShadowButton mergeButton = ShadowButton.byText("Объединить");

    @Step("Проверить заголовок страницы")
    public ComparingDuplicatesPage checkHeader(String... breadCrumbs) {
        header.checkPath(breadCrumbs);
        return this;
    }

    @Step("Проверить наличие заголовка страницы")
    public ComparingDuplicatesPage checkVisibleHeader(Boolean expected) {
        header.checkVisible(expected);
        return this;
    }

    @Step("Проверить отображение имени на странице сравнения у \"{candidate.name}\"")
    public ComparingDuplicatesPage checkFIO(ComparingBlock.CandidateType candidateType, CandidateModel candidate) {
        block.getGeneralBlock().checkFullName(candidateType, candidate.getName());
        return this;
    }

    @Step("Проверить наличие кнопок")
    public ComparingDuplicatesPage checkButtons() {
        differentCandidatesButton.checkVisible(true);
        mergeButton.checkVisible(true);
        return this;
    }

    @Step("Кликнуть кнопку \"Сохранить и сравнить позже\"")
    public CandidateViewPage clickSave() {
        compareLaterButton.click();
        return new CandidateViewPage();
    }

    @Step("Кликнуть кнопку \"Это разные кандидаты\"")
    public CandidateViewPage clickDifferentCandidates() {
        differentCandidatesButton.click();
        return new CandidateViewPage();
    }

    @Step("Кликнуть кнопку \"Объединить\"")
    public void clickMerge() {
        mergeButton.click();
    }
}
