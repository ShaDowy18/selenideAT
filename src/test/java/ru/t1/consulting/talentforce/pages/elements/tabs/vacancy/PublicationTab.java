package ru.t1.consulting.talentforce.pages.elements.tabs.vacancy;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.Element;
import ru.t1.consulting.talentforce.utils.annotation.Id;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.not;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$x;

@Id(value = "pane-publicator")
@Title(name = "Публикатор")
public class PublicationTab extends Element {

    public PublicationTab() {
        super($x("//div[@id='pane-publicator']"));
    }
    RegularButton publishButton = RegularButton.byText("Опубликовать", getSelf());
    RegularButton linkWithPublicationButton = RegularButton.byText("Связать с публикацией", getSelf());

    @Step("Проверить видимость кнопок на вкладке")
    public PublicationTab checkVisibleButton(boolean expectedVisible) {
        publishButton.checkVisible(expectedVisible);
        linkWithPublicationButton.checkVisible(expectedVisible);
        return this;
    }

    @Step("Проверить наличие публикаций")
    public PublicationTab checkPresencePublications(boolean expectedPresence) {
        getSelf().$(".alert.alert--info")
                .should(expectedPresence ? not(visible) : text("Эта вакансия еще не публиковалась на работных сайтах"));
        return this;
    }
}
