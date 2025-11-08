package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import org.openqa.selenium.Keys;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateAttachmentPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;

import java.util.List;

import static com.codeborne.selenide.CollectionCondition.containExactTextsCaseSensitive;
import static com.codeborne.selenide.CollectionCondition.size;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.*;
import static ru.t1.consulting.talentforce.pages.elements.table.VacancyTable.VacancyTableColumns.CUSTOM_NAME;

/**
 * Таблица вакансий
 */
@Getter
public class VacancyTable extends Table {

    CandidateAttachmentPage candidateAttachmentPage = new CandidateAttachmentPage();

    public VacancyTable(SelenideElement self) {
        super(self);
    }

    @Step("Проверить соответствие заголовков")
    public VacancyTable checkHeadings(List<String> headings) {
        getHeadingElements(false)
                .shouldHave(containExactTextsCaseSensitive(headings));
        return this;
    }

    @Step("Проверить кликабельность кнопки \"Настройка столбцов\"")
    public VacancyTable checkButtonColumnsSettings() {
        $x("//div[@class='table-settings__button']/button").shouldBe(clickable);
        return this;
    }

    @Step("Проверить количество вакансий")
    public VacancyTable checkVacancyCount(int count) {
        getRows().shouldHave(size(count));
        return this;
    }

    @Step("Проверить список значений столбца \"{filed.name}\"")
    public VacancyTable checkListValues(VacancyTableColumns field, List<String> values) {
        getMapColumnsAndListValues().get(field.getName()).shouldHave(CollectionCondition.containExactTextsCaseSensitive(values));
        return this;
    }

    @Step("Проверить значение поля \"{field.name}\"")
    public VacancyTable checkFieldValue(VacancyTableColumns field, VacancyModel vacancy, String value) {
        getCell(field.getName(), vacancy.getName(), vacancy.getHrpac_vacancy_user_name()).shouldHave(text(value));
        return this;
    }

    @Step("Проверить значение поля \"{field.name}\"")
    public void checkFieldValue(VacancyTableColumns field, String vacancyName, String value) {
        getCell(field.getName(), vacancyName).shouldHave(text(value));
    }

    @Step("Перейти в карточку вакансии")
    public VacancyViewPage goToVacancy(VacancyModel vacancy) {
        getRow(vacancy.getHrpac_vacancy_user_name()).get(1).click();
        return page(VacancyViewPage.class);
    }

    @Step("Ввести пользовательское наименование")
    public VacancyTable inputUserName(VacancyModel vacancy, String userName) {
        SelenideElement cell = getCell(CUSTOM_NAME.getName(), vacancy.getHrpac_vacancy_user_name());
        cell.click();
        cell.$x(".//input[@type='text']").sendKeys(Keys.chord(Keys.CONTROL, "a", Keys.DELETE));
        cell.$x(".//input[@type='text']").sendKeys(userName);
        actions().sendKeys(Keys.ENTER).perform();
        return this;
    }

    /**
     * Проверить активность чек-боксов всех вакансий - {expectedActive}
     */
    public VacancyTable checkSelectionAllVacancies(boolean expectedActive) {
        checkSelectionAllRows(expectedActive);
        return this;
    }

    /**
     * Проверить активность чекбокса выбора вакансии - {expectedActive}
     */
    public VacancyTable checkVacancySelected(VacancyModel vacancy, boolean expectedActive) {
        checkRowSelected(expectedActive, vacancy.getHrpac_vacancy_user_name());
        return this;
    }

    @Step("Выбрать вакансию из списка")
    public VacancyTable selectVacancy(VacancyModel vacancy) {
        setCheckboxRow(true, vacancy.getHrpac_vacancy_user_name());
        return this;
    }

    /**
     * Установить чек-бокс "Выбрать все" в положение
     */
    public VacancyTable clickSelectAll(boolean state) {
        setCheckboxSelectAll(state);
        return this;
    }

    @Getter
    public enum VacancyTableColumns {
        TITLE("Наименование"),
        CUSTOM_NAME("Пользовательское наименование"),
        STATUS("Статус"),
        REASON_FOR_OPENING("Причина открытия"),
        KEY_SKILLS("Ключевые навыки"),
        LOCATION("Локация"),
        GRADE("Грейд"),
        DIFFICULTY_LEVEL("Уровень сложности вакансии"),
        DESIRABLE_SKILLS("Желательные навыки"),
        BUSINESS_DIRECTOR("Директор БЮ/Зам. директора БЮ"),
        BUSINESS_UNIT("Бизнес Юнит"),
        PROJECT("Проект"),
        DEPARTMENT("Отдел"),
        DIRECTION("Направление/блок"),
        PROJECT_DIRECTOR("Директор проекта/Руководитель проекта"),
        LINE_MANAGER("Линейный руководитель"),
        RECRUITER("Рекрутер"),
        ADDITIONAL_RECRUITERS("Дополнительные рекрутеры"),
        SPECTATORS("Наблюдатели"),
        ADDITIONAL_MANAGERS("Дополнительные менеджеры"),
        DATE_CHANGE_STATUS("Дата смены статуса вакансии"),
        EXPERIENCE_FROM("Опыт работы от"),
        EXPERIENCE_TO("Опыт работы до"),
        SALARY_FROM("Оклад, от"),
        SALARY_TO("Оклад, до"),
        PUBLICATION("Публикации");

        final String name;

        VacancyTableColumns(String name) {
            this.name = name;
        }
    }
}
