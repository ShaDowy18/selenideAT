package ru.t1.consulting.talentforce.pages.reportsModule;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.pages.BasePage;
import ru.t1.consulting.talentforce.utils.annotation.Page;

import static com.codeborne.selenide.Selenide.$x;

/**
 * Главная страница
 */
@Page(url = "/index.php?module=AOR_Reports&action=DetailView&record={0}")
public class ReportsDetailViewPage extends BasePage {

    /**
     * Элементы страницы просмотра отчета
     */

    SelenideElement filtersBlock = $x("//h3[text()='Фильтры']/parent::div"); // Блок фильтров


    @Step("Проверить отображение блока фильтров в отчете")
    public void checkFiltersBlock() {
        getFrame();
        filtersBlock.shouldBe(Condition.visible);
    }

}
