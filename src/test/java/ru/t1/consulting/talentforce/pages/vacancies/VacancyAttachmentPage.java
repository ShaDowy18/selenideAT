package ru.t1.consulting.talentforce.pages.vacancies;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.pages.components.regular.RegularButton;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.FilterModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.ModalWindow;
import ru.t1.consulting.talentforce.pages.elements.modalwindows.SortingModalWindow;
import ru.t1.consulting.talentforce.pages.elements.table.CandidateTable;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.page;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyAttachmentPage.AttachmentButton.*;


@Title(name = "Прикрепление кандидатов")
@Page(url = "vacancies/AttachmentPage/{0}")
public class VacancyAttachmentPage extends BasePage {


    @Getter
    CandidateTable candidateTable = new CandidateTable($x("//div[contains(@class,'table__wrapper attachment__table')]"));
    SelenideElement searchInput = $x("//div[@class='attachment']//input[@name='search']");

    @Step("Проверить \"Навигационную цепочку\"")
    public VacancyAttachmentPage checkBreadCrumbs(String... breadCrumb) {
        $x("//div[@class='module-part']//img[contains(@src,'Dulitcase')]").shouldBe(visible);
        for (String header : breadCrumb) {
            $x("//*[@class='bread-crumbs']")
                    .shouldHave(text(header));
        }
        return this;
    }

    @Step("Проверить кликабельности кнопки \"{button.name}\"")
    public VacancyAttachmentPage checkButton(AttachmentButton button, boolean expectedClickable) {
        RegularButton.byText(button.name).checkClickable(expectedClickable);
        return this;
    }
    @Step("Проверить кликабельности кнопки \"{button.name}\"")
    public VacancyAttachmentPage checkButtonByIcon(AttachmentButton button, boolean expectedClickable) {
        RegularButton.byIcon(button).checkClickable(expectedClickable);
        return this;
    }

    @Step("Кликнуть по кнопке {\"name\"}")
    public VacancyAttachmentPage clickButton(AttachmentButton button) {
        RegularButton.byText(button.name).click();
        return this;
    }

    @Step("Кликнуть по кнопке \"Фильтр\"")
    public FilterModalWindow clickButtonFilter() {
        RegularButton.byIcon(FILTER_BUTTON).click();
        return page(FilterModalWindow.class);
    }

    @Step("Кликнуть по кнопке \"Сортировка\"")
    public SortingModalWindow clickButtonSorting() {
        RegularButton.byIcon(SORT_BUTTON).click();
        return page(SortingModalWindow.class);
    }

    @Step("Проверить отображения иконки активного фильтра")
    public VacancyAttachmentPage checkActiveFilterIcon(boolean expectedVisible) {
        RegularButton.byIcon(FILTER_BUTTON).getSelf().$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible).because("Активность фильтра"));
        return this;
    }

    @Step("Проверить отображения иконки активной сортировки")
    public VacancyAttachmentPage checkActiveSortingIcon(boolean expectedVisible) {
        RegularButton.byIcon(SORT_BUTTON).getSelf().$x("./ancestor::div[@class='button-wrapper']/div[@class='red-circle']")
                .shouldBe(expectedVisible ? visible : not(visible));
        return this;
    }

    @Step("Кликнуть по кнопке \"Прикрепить\"")
    public ModalWindow clickButtonAttach() {
        RegularButton.byText(ATTACH_BUTTON.name).click();
        return new ModalWindow("Прикрепить кандидата?")
                .checkVisible(true);
    }

    @Step("Проверить кликабельность поля поиска")
    public VacancyAttachmentPage checkInputSearch(boolean expectedClickable) {
        searchInput.shouldBe(expectedClickable ? clickable : not(clickable));
        return this;
    }

    @Step("Ввести ФИО кандидата в поле поиска \"Полное имя\"")
    public VacancyAttachmentPage inputSearch(String name) {
        searchInput.shouldBe(clickable).sendKeys(name);
        return this;
    }

    @Step("Проверить количество выделенных кандидатов")
    public VacancyAttachmentPage checkCountCandidatesSelected(int count) {
        RegularButton.byText(ATTACH_BUTTON.name).getSelf().shouldHave(text("Прикрепить (" + count + ")"));
        return this;
    }

    public VacancyAttachmentPage checkButtonText(AttachmentButton button, String text) {
        RegularButton.byText(button.name).getSelf().shouldHave(exactText(text));
        return this;
    }


    public enum AttachmentButton {
        ATTACH_BUTTON("Прикрепить", "Attach"),
        CANCEL_BUTTON("Отменить", "Cancel"),
        FILTER_BUTTON("Фильтр", "Filter"),
        SORT_BUTTON("Сортировка", "Descending");

        private final String name;
        private final String iconName;

        AttachmentButton(String name, String iconName) {
            this.name = name;
            this.iconName = iconName;
        }
        public String getName() {
            return name;
        }

        public String getIconName() {
            return iconName;
        }
    }
}
