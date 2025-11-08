package ru.t1.consulting.talentforce.pages.administrationPanel.Administration.RolePages;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Allure;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.Alert;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.List;

import static com.codeborne.selenide.Condition.selected;
import static com.codeborne.selenide.Selenide.$x;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;


/**
 * Класс для работы со страницей просмотра Роли
 */

@BackPage
@Title(name = "Карточка роли")
@Page(url = "/index.php?module=ACLRoles&action=DetailView&record={0}")
public class RoleDetailViewPage extends PanelAdministrationPage {

    SelenideElement saveButton = $x("//input[@id='SAVE_HEADER']");

    @Step("Установить значение(-я) для поля \"{field.name}\"")
    public RoleDetailViewPage selectValue(RoleFields field, String value) {
        $x("//select[contains(@name,'" + field.getXpath() + "')]//option[normalize-space()='" + value + "']").click();
        return this;
    }

    /**
     * Используется для выбора значения в остальных(неосновных) модулях
     */
    public RoleDetailViewPage selectValue(String moduleName, CustomSettingsActions action, String optionValue) {
        step("Выбрать значение \"" + optionValue + "\" для действия \"" + action.getName() + "\" в модуле \"" + moduleName + "\"", () ->
                $x(String.format("//tr/td[normalize-space()='%s']/following::select[@class='%s'][1]", moduleName, action.getValue()))
                        .shouldBe(enabled)
                        .selectOption(optionValue));
        return this;
    }

    /**
     * Используется для выбора значения в остальных(неосновных) модулях (по ID настройки)
     */
    public RoleDetailViewPage selectValueById(String settingId, CustomSettingsActions action, String optionValue) {
        step("Выбрать значение \"" + optionValue + "\" для действия \"" + action.getName() + "\" в модуле с ID \"" + settingId + "\"", () ->
                $x(String.format("//tr[@id='%s']//select[@class='%s'][1]", settingId, action.getValue()))
                        .shouldBe(enabled)
                        .selectOption(optionValue));
        return this;
    }

    @Step("Очистить значения для поля \"{field.name}\"")
    public RoleDetailViewPage unselectValues(RoleFields field) {
        ElementsCollection selectedOptions = $x("//select[contains(@name,'" + field.getXpath() + "')]").getSelectedOptions();
        if (selectedOptions.isEmpty()) {
            Allure.addAttachment("Выбранные значения", "Список выбранных опций у роли пуст");
        } else {
            for (SelenideElement elem : selectedOptions) {
                elem.click();
            }
        }
        return this;
    }

    public RoleDetailViewPage checkValueAllChecked(RoleFields field) {
        checkValue(field, $x("//select[contains(@name,'" + field.getXpath() + "')]").getOptions().texts());
        return this;
    }

    @Step("Проверить выбранные значения поля \"{field.name}\"")
    public RoleDetailViewPage checkValue(RoleFields field, List<String> values) {
        for (String value : values) {
            $x("//select[contains(@name,'" + field.getXpath() + "')]//option[normalize-space()='" + value + "']")
                    .shouldHave(selected);
        }
        return this;
    }

    @Step("Установить чек-бокс \"{checkboxName}\"")
    public RoleDetailViewPage setCheckbox(RoleCheckbox checkboxName, boolean selected) {
        $x("//input[contains(@name,'" + checkboxName.xpath + "')]").setSelected(selected);
        return this;
    }

    @Step("Проверить значение чек-бокса \"{checkBox.name}\"")
    public RoleDetailViewPage checkCheckbox(RoleCheckbox checkBox, boolean checked) {
        SelenideElement checkbox = $x("//input[contains(@name,'" + checkBox.getName() + "')]");
        assertThat(checkbox.isSelected()).isEqualTo(checked);
        return this;
    }

    public void delete(boolean confirm) {
        step("Удалить роль " + (confirm ? "с подтверждением" : "без подтверждения"), () -> {
            $x("//input[@title='Удалить']").shouldBe(clickable).click();
            Alert alert = Selenide.switchTo().alert();
            assertThat(alert.getText()).isEqualTo("Вы действительно хотите удалить эту запись?");
            if (confirm)
                alert.accept();
            else
                alert.dismiss();
        });
    }

    @Step("Сохранить роль")
    public RoleDetailViewPage save() {
        saveButton.scrollIntoView("{block: \"center\"}").doubleClick();
        Selenide.sleep(3000);
        return this;
    }

    @Step("Проверить наименование роли")
    public void checkTitleRole(String roleName) {
        $x("//div[@class='moduleTitle']").shouldHave(Condition.text(roleName));
    }

    @Getter
    public enum RoleCheckbox {
        ADMINISTRATION_PANEL_ACCESS("custom_role[AccessToAdminPanel]", "Доступ к панели администратора"),
        EXECUTOR_RIGHTS("custom_role[executor]", "Права для исполнителя"),
        EMPLOYER_RIGHTS("custom_role[employer]", "Права для нанимателя"),
        //Права для кандидата
        CREATE_CANDIDATE("[HRPAC_CANDIDATES][create]", "Создание кандидата"),
        IMPORT_CANDIDATES("[HRPAC_CANDIDATES][import_candidates]", "Импорт кандидатов"),
        SHARE_CANDIDATE("[HRPAC_CANDIDATES][share_candidate_in_telegram]", "Поделиться кандидатом"),
        SEND_MAIL("[HRPAC_CANDIDATES][send_mail]", "Отправить письмо"),
        FORM_OFFER("[HRPAC_CANDIDATES][form_offer]", "Сформировать оффер"),
        SEND_PD("[HRPAC_CANDIDATES][send_pd]", "Отправить согласие ПнД"),
        CREATE_EVENT("[HRPAC_CANDIDATES][create_event]", "Назначить встречу"),
        SAVE_RESUME("[HRPAC_CANDIDATES][save_resume]", "Сохранить резюме"),
        EXPORT_RESUME("[HRPAC_CANDIDATES][export_resume]", "Экспорт резюме"),
        //Права для вакансии
        CREATE_VACANCY("[HRPAC_VACANCY][create]", "Создание вакансии"),
        ATTACH_CANDIDATE("[HRPAC_VACANCY][pick_candidate]", "Прикрепить кандидата"),
        DUPLICATE("[HRPAC_VACANCY][duplicate]", "Дублировать вакансию"),
        SAVE_AS_TEMPLATE("[HRPAC_VACANCY][save_as_template]", "Сохранить как шаблон"),
        CHANGE_STATUS("[status_id]", "Смена статуса"),
        CREATE_REQUESTS("[HRPAC_COORDINATION_REQUESTS][create]", "Создание заявки");

        public final String name;
        private final String xpath;

        RoleCheckbox(String xpath, String name) {
            this.xpath = xpath;
            this.name = name;
        }
    }

    @Getter
    public enum RoleFields {
        ACCESS_TO_REQUESTS("[HRPAC_COORDINATION_REQUESTS][permission]", "Доступ к модулю Заявки"),
        ACCESS_TO_SELECTION_PANEL("[panel_Selection][permission", "Доступ к модулю Панель подбора"),
        //Права для кандидата
        ACCESS_TO_CANDIDATE("[HRPAC_CANDIDATES][permission]", "Доступ к модулю Кандидат"),
        DELETE_CANDIDATE("[HRPAC_CANDIDATES][delete]", "Удаление Кандидата"),
        EDIT_CANDIDATE("[HRPAC_CANDIDATES][edit]", "Правка Кандидата"),
        CANDIDATE_LIST("[HRPAC_CANDIDATES][list]", "Список кандидатов"),
        VIEW_CANDIDATES("[HRPAC_CANDIDATES][detail]", "Просмотре Кандидата"),
        APPLY_FOR("[HRPAC_CANDIDATES][apply_for]", "Прикрепить к вакансии"),
        CHANGING_SELECTION_STAGE("custom_role[HRPAC_CANDIDATES][access_to_stages]", "Кандидат доступен на этапах"),
        SLA_AT_STAGE("custom_role[HRPAC_CANDIDATES][sla][]", "SLA на этапе подбора"),
        //Права для вакансии
        ACCESS_TO_VACANCY("[HRPAC_VACANCY][permission]", "Доступ к модулю Вакансия"),
        ATTACH_TO_VACANCY("apply_for", "Прикрепить к вакансии"),
        DELETE_VACANCY("[HRPAC_VACANCY][delete]", "Удаление вакансии"),
        EDIT_VACANCY("[HRPAC_VACANCY][edit]", "Правка вакансии"),
        VACANCY_LIST("[HRPAC_VACANCY][list]", "Список вакансий"),
        VIEW_VACANCY("[HRPAC_VACANCY][detail]", "Просмотр вакансии"),
        OPEN_POSITION("[open_positions]", "Открыть позиции"),
        CANCEL_POSITION("[cancel_positions]", "Закрыть позиции"),
        CHANGE_STATUS("[status_id]", "Смена статуса"),
        CHANGE_SELECTION_STAGE("[change_selection_stage]", "Смена этапа подбора кандидата"),

        VACANCY_MEMBER("access_to_panel_selection", "Участник вакансии в Панели подбора");

        public final String name;
        private final String xpath;

        RoleFields(String xpath, String name) {
            this.xpath = xpath;
            this.name = name;
        }
    }

    @Getter
    public enum CustomSettingsActions {
        ACCESS("Доступ к модулю", "access"),
        DELETE("Удаление", "delete"),
        EDIT("Правка", "edit"),
        EXPORT("Экспорт", "export"),
        IMPORT("Импорт", "import"),
        LIST("Список", "list"),
        MASS_UPDATE("Массовое обновление", "massupdate"),
        VIEW("Просмотр", "view");

        public final String name;
        private final String value;

        CustomSettingsActions(String name, String value) {
            this.name = name;
            this.value = value;
        }
    }
}
