package ru.t1.consulting.talentforce.pages.administrationPanel.Administration;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.Objects;

import static com.codeborne.selenide.Selenide.$;

/**
 * Класс для работы со страницей настройки "Панели подбора"
 *
 * @deprecated
 */

@Deprecated
@Title(name = "Панель подбора")
@Page(url = "index.php?module=ConfiguratorCustom&action=EditView&parentModule=panel_Selection")
public class PanelSelectionEditViewPage extends PanelAdministrationPage {


    SelenideElement globalLinks = $(By.xpath("//button[contains(@class,'user-menu-button')]"));

    SelenideElement iterationNumber = $(By.xpath("//input[@name='iteration_number']")); //Поле "Количество прогружаемых карточек"

    SelenideElement excludeStage = $(By.xpath("//input[@name='exclude_stages-input']")); //Поле "Этапы подбора, скрываемые в панели подбора"

    SelenideElement panelStatuses = $(By.xpath("//input[@name='panel_statuses-input']")); //Поле "Вакансии, отображаемые в панели подбора"

    SelenideElement buttonSave = $(By.xpath("//input[@name='save']")); //Кнопка "Сохранить"

    SelenideElement buttonRestore = $(By.xpath("//input[@name='restore']")); //Кнопка "Восстановить"

    SelenideElement buttonCancel = $(By.xpath("//input[@name='cancel']")); //Кнопка "Отказаться"

    //------------------------------------------------------------------------------------------------------------------

    @Step("Получить значение поля \"Количество прогружаемых карточек\"")
    public int getCountCardUploaded() {
        return Integer.parseInt(Objects.requireNonNull(iterationNumber.getAttribute("value")));
    }
}
