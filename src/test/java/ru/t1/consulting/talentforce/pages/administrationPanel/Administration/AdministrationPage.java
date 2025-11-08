package ru.t1.consulting.talentforce.pages.administrationPanel.Administration;


import com.codeborne.selenide.Condition;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.pages.administrationPanel.PanelAdministrationPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;

/**
 * Класс для работы со страницей "Администрирование"
 */

@BackPage
@Title(name = "Администрирование")
@Page(url = "index.php?module=Administration")
public class AdministrationPage extends PanelAdministrationPage {

    @Step("Проверить, что открыта страница Администрирования")
    public AdministrationPage checkAdministrationPageIsOpen() {
        $x("//div[@class='moduleTitle']").shouldHave(Condition.text("Администрирование"));
        return this;
    }

    @Step("Переход в подраздел \"{sectionName}\"")
    public void goToSubsection(AdministrationSections sections) {
        getFrame();
        $x("//a[@class='tabDetailViewDL2Link' and .='" + sections.getName() + "']").click();
    }

    public <T> T goToSubsection(AdministrationSections sections, Class<T> moduleClass) {
        step("Перейти в подраздел " + sections.getName(), () ->
                $x("//a[@class='tabDetailViewDL2Link' and .='" + sections.getName() + "']").click());
        return page(moduleClass);
    }

    @Getter
    public enum AdministrationSections {
        //Пользователи
        //Создание, редактирование, включение/отключение профилей пользователей системы.
        USER_MANAGMENT("Управление пользователями"),
        ROLE_MANAGMENT("Управление ролями"),
        PASSWORD_MANAGMENT("Управление паролями"),
        CREATE_USER_GROUPS("Создание Групп пользователей"),
        MANAGE_USER_GROUPS("Управление Группами пользователей"),
        //Пользовательские конфигурационные настройки
        //Настройки значений по умолчанию, ссылок на внешние ресурсы, ключевых этапов подбора и статусов вакансий.
        VACANCY("Вакансии"),
        SELECTION_PANEL("Панель подбора"),
        CANDIDATES_VERIFICATION("Проверка кандидатов"),
        EXTERNAL_SERVICES("Внешние сервисы"),
        ORGANISATION_STUFF_STRUCTURE("Организационно-штатная структура"),
        OFFERS("Офферы"),
        PERSONAL_DATA("Персональные данные"),
        CAREER_PORTAL("Карьерный портал"),
        SETTINGS_REPORT_IN_FORM_GRAPH("Настройка отчетов в форме графика"),
        //Согласование
        //Настройка значений для процесса согласования
        APPROVAL_STATUSES("Статусы согласования"),
        SETTING_UP_APPROVAL_STATUSES("Настройка статусов согласования"),
        APPROVAL_SCENARIOS("Сценарии согласования"),
        APPROVAL_PROCESSES("Шаблоны e-mail уведомлений при согласовании"),
        //Система
        //Конфигурирование системных настроек. Часть выполненных здесь стандартных настроек может перезаписана
        //пользователями на странице настройки личных параметров пользователя.
        SETTING_UP_CONFIGURATION("Настройка конфигурации"),
        SETTING_UP_CONFIGURATION_PERSONAL_ACCOUNT("Настройка конфигурации личного кабинета"),
        IMPORT_MASER("Мастер импорта"),
        CURRENCY("Валюта"),
        RECOVERY("Восстановление"),
        SCHEDULER("Планировщик"),
        O2AUTH_CLIENTS("OAuth2 клиенты и ключи"),
        STATUS_EXTERNAL_SERVICES("Состояние внешних сервисов"),
        //E-mail
        //Управление входящими и исходящими письмами. Настройки должны быть сконфигурированы для того, чтобы обеспечить
        // пользователям возможность рассылки писем и новостей компании.
        SETTING_UP_EMAIL("Настройка E-mail"),
        INBOUND_EMAIL("Входящие E-mail"),
        OUTBOUND_EMAIL("Исходящие E-mail"),
        //Поиск дублей
        DUPLICATES_SETTINGS("Настройка поиска дублей"),
        //Инструментарий разработчика
        //Создание и редактирование макетов модулей, управление стандартными и пользовательскими полями, настройка закладок.
        STUDIO("Студия"),
        RENAME_MODULE_TABS("Переименование закладок модулей"),
        SETTING_UP_TABS_AND_SUBPANELS("Настройка отображения закладок и субпанелей"),
        SETTING_UP_GENERATE_KANBAN_STATUSES("Настройки формирования статусов kanban"),
        //Настройка исключений для рабочего графика
        //Настройка графика работы и его исключений
        WORK_SCHEDULE_EXCEPTIONS("Исключения Рабочего графика"),
        WORK_SCHEDULE("График работы");

        private final String name;

        AdministrationSections(String name) {
            this.name = name;
        }

    }

}
