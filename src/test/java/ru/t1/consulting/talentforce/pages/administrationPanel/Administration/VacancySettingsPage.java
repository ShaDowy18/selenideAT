package ru.t1.consulting.talentforce.pages.administrationPanel.Administration;

import com.codeborne.selenide.ElementsCollection;
import io.qameta.allure.Step;
import lombok.SneakyThrows;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.List;

import static com.codeborne.selenide.Selenide.$;

/**
 * Класс для работы со страницей Настройки Вакансии
 */

@BackPage
@Title(name = "Настройки Вакансии")
@Page(url = "/index.php?module=ConfiguratorCustom&action=EditView&parentModule=HRPAC_VACANCY")
public class VacancySettingsPage extends PanelAdministrationPage {

    @Step("Получить значение поля \"Смена статуса при завершении подбора\"")
    public String getEndSelectionStatus() {
        return $(By.id("status_closed")).getValue();
    }

    @SneakyThrows
    @Step("Получить значение поля \"Смена статуса при отмене подбора\"")
    public List<String> getSelectionCancelStatus() {
        ElementsCollection statuses = $(By.id("statuses_blocked_for_change")).getSelectedOptions();
        if (statuses.isEmpty()) {
            throw new Exception("Отсутствуют этапы заблокированные для смены");
        }
        return statuses.asFixedIterable()
                .stream()
                .map(elem -> elem.getAttribute("text")).toList();
    }

    @Step("Получить значение поля \"Уровень сложности вакансии по умолчанию\"")
    public String getDefaultDifficultLevel() {
        String difficultyLevel = $(By.id("difficulty_level_name")).getValue();
        return (difficultyLevel == null || difficultyLevel.isEmpty()) ? "Базовая" : difficultyLevel;
    }

    @Step("Получить значение поля \"Статус вакансии по умолчанию\"")
    public String getDefaultStatus() {
        return $(By.id("status_default")).getValue();
    }

    @Step("Получить значение поля \"Локация вакансии по умолчанию\"")
    public String getDefaultLocation() {
        return $(By.id("location_default_name")).getValue();
    }

    @Step("Сохранить изменения")
    public VacancySettingsPage clickSave() {
        $(By.id("CustomConfigureSettings_save_button")).click();
        return this;
    }
}
