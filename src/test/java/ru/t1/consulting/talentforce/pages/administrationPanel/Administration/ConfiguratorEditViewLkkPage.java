package ru.t1.consulting.talentforce.pages.administrationPanel.Administration;

import io.qameta.allure.Step;
import org.openqa.selenium.support.ui.Select;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.ProxyPage;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.List;

import static com.codeborne.selenide.Selenide.$x;

/**
 * Класс для работы со страницей "Настройка конфигурации личного кабинета кандидата
 */

@ProxyPage
@Title(name = "Настройка конфигурации личного кабинета")
@Page(url = "/index.php?module=Configurator&action=EditViewLkk")
public class ConfiguratorEditViewLkkPage extends PanelAdministrationPage {

    @Step("Установить значения для поля \"Анкета СБ\": {stages}")
    public ConfiguratorEditViewLkkPage selectValueQuestionnaireSecurityService(String stage, String... stages) {
        $x("//select[@name='lkk_candidate_questionnaire[]']").selectOptionByValue(stage, stages);
        return this;
    }

    @Step("Установить значения для поля \"{nameQuestionnaire}\": {stages}")
    public ConfiguratorEditViewLkkPage selectedValue(QuestionnaireName questionnaireName, List<VerificationStage> stages) {
        for (VerificationStage stage : stages)
            new Select($x("//select[@name='" + questionnaireName.name + "']")).selectByValue(stage.getValue());
        return this;
    }

    @Step("Удалить значения для поля \"{nameQuestionnaire}\": {stages}")
    public ConfiguratorEditViewLkkPage deselectedValue(QuestionnaireName questionnaireName, List<VerificationStage> stages) {
        for (VerificationStage stage : stages)
            new Select($x("//select[@name='" + questionnaireName.name + "']")).deselectByValue(stage.getValue());
        return this;
    }

    public enum QuestionnaireName {
        FIELD_SECURITY_SERVICE("lkk_candidate_questionnaire[]"),
        FIELD_HR("status_hr");

        public final String name;

        QuestionnaireName(String name) {
            this.name = name;
        }
    }

}
