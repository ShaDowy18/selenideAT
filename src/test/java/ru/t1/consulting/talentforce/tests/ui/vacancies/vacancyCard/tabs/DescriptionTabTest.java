package ru.t1.consulting.talentforce.tests.ui.vacancies.vacancyCard.tabs;

import com.codeborne.selenide.Selenide;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyEditPage;
import ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.DESCRIPTION;
import static ru.t1.consulting.talentforce.pages.elements.tabs.vacancy.DescriptionTab.DescriptionFields.PROJECT;
import static ru.t1.consulting.talentforce.pages.vacancies.VacancyViewPage.VacancyButton.EDIT_BUTTON;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("slavrentev")
@Priority(PriorityLevel.HIGH)
@Epic("Вакансии")
@Feature("Карточка вакансии")
@DisplayName("Вкладки")
@Story("Вкладка \"Описание\"")
public class DescriptionTabTest extends BaseTest {

    private final String newDescription = "Новое описание автотестовой вакансии";
    private UserModel user;
    private VacancyModel vacancy;
    private DescriptionTab descriptionTab;
    private VacancyViewPage vacancyPage;
    private String project;
    private String actualProjectDescription;
    private String longProjectDescription;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        vacancy = vacancyManager.createVacancy();
        project = sql.getSQLVacancies().getProject(vacancy.getProject_id_c());
        actualProjectDescription = sql.getSQLVacancies().getProjectDescription(vacancy.getProject_id_c());
        sql.getSQLVacancies().addProjectDescription(vacancy.getProject_id_c(), "Описание " + project);
        vacancyPage = openPage(user, VacancyViewPage.class, vacancy.getId());
        descriptionTab = vacancyPage.goToTab(DescriptionTab.class);
        longProjectDescription = "Проект «Нота Юнион»: Инновационная Платформа для Комплексной Автоматизации HR-Процессов и Управления Талантами\n" +
                "Введение: Вызовы современного HR и цифровой ответ\n" +
                "В условиях высокой конкуренции за таланты, динамичного рынка труда и растущих требований к операционной эффективности, HR-департаменты среднего и крупного бизнеса сталкиваются с беспрецедентным давлением. Рутинные операции, такие как сортировка сотен резюме, координация собеседований и оформление документов, отнимают до 70% времени специалистов, отвлекая их от стратегических задач: развития корпоративной культуры, управления эффективностью и построения кадрового резерва. Именно этот вызов призвана решить платформа «Нота Юнион» — современная, комплексная российская система, разработанная экспертами Холдинга Т1. Это не просто инструмент для автоматизации рекрутинга, а целостная экосистема для управления человеческим капиталом на всех этапах его взаимодействия с компанией: от первого отклика на вакансию до успешной интеграции в коллектив.\n" +
                "Комплексный подход как ключевое преимущество\n" +
                "Главное отличие «Нота Юнион» от множества точечных решений на рынке — это ее всеохватывающий характер. Платформа предлагает не набор разрозненных функций, а единое, логически связанное пространство для всех участников процесса: рекрутеров, линейных руководителей, HR-бизнес-партнеров и самих кандидатов. Такой подход обеспечивает беспрецедентную прозрачность, скоординированность действий и исключает потерю информации на стыках между различными этапами. Система построена на глубоком понимании специфики российского рынка труда, корпоративного законодательства и практик ведения документации, что делает ее внедрение максимально комфортным и соответствующим реалиям бизнеса в РФ.\n" +
                "Глубокий обзор функциональных возможностей и модулей\n" +
                "Ядро платформы составляют мощные модули, которые трансформируют каждый аспект работы с персоналом:\n" +
                "1. Интеллектуальная система подбора (ATS/RMS): Это гораздо больше, чем база данных резюме. Модуль автоматизирует публикацию вакансий на множестве job-сайтов одновременно, используя машинное обучение для первичного анализа и ранжирования входящих откликов по критериям, заданным рекрутером. Это позволяет специалисту в первую очередь обращать внимание на наиболее релевантных кандидатов, экономя до 80% времени на стадии скрининга.\n" +
                "2. Управление воронками и аналитика: Каждая вакансия представляет собой настраиваемую воронку подбора. Система автоматически собирает и визуализирует ключевые метрики: конверсию на каждом этапе, среднее время закрытия вакансии, источник наиболее эффективных кандидатов и стоимость найма. Эти данные дают HR-директорам мощный инструмент для анализа эффективности рекрутинговой стратегии и принятия обоснованных кадровых решений.\n" +
                "3. Стандартизация оценки: Чек-листы и конструктор процессов: Для обеспечения объективности и единообразия подхода платформа позволяет создавать детализированные чек-листы для оценки кандидатов на каждом типе позиций. Это исключает субъективизм и гарантирует, что все интервьюеры оценивают соискателей по одинаковым, заранее утвержденным компанией критериям.\n" +
                "4. Единая коммуникационная среда: «Нота Юнион» интегрирует в себя все каналы связи: электронную почту, Telegram, WhatsApp. Вся переписка с каждым кандидатом автоматически сохраняется в его карточке, создавая полную историю взаимодействий. Это избавляет от необходимости переключаться между почтой, мессенджерами и базой данных.\n" +
                "5. Пребординг и онбординг: Платформа не заканчивает свою работу после оффера. Она автоматизирует процессы интеграции нового сотрудника: рассылает приветственные письма с необходимой информацией, формирует план онбординга, отслеживает выполнение задач и собирает обратную связь, значительно ускоряя время адаптации и снижая процент вылета новичков на испытательном сроке.\n" +
                "6. Личный кабинет кандидата: Процесс трудоустройства становится прозрачным и комфортным для соискателя. Он в реальном времени видит статус рассмотрения своей заявки, может самостоятельно загружать документы, получать уведомления и согласовывать время интервью, что формирует крайне положительный опыт и усиливает employer brand компании.\n" +
                "Технологическая мощь и гибкость платформы\n" +
                "«Нота Юнион» построена на передовой технологической базе, обеспечивающей как высокую производительность, так и легкую адаптацию под нужды бизнеса.\n" +
                "Low-code платформа: Бизнес-аналитики и HR-специалисты могут самостоятельно, без привлечения дорогостоящих разработчиков, настраивать бизнес-процессы, формы, этапы воронок и отчеты с помощью визуального конструктора. Это обеспечивает невероятную гибкость и скорость изменений.\n" +
                "Открытый API: Платформа легко интегрируется с любыми корпоративными системами: 1С, SAP, системами электронного документооборота (СЭД), биллинга и корпоративными порталами. Данные синхронизируются в режиме реального времени, устраняя необходимость двойного ввода.\n" +
                "Варианты развертывания: Компании могут выбрать облачное решение (SaaS) для быстрого старта и минимальных затрат на инфраструктуру или коробочную версию с установкой на собственные сервера для максимального контроля над данными и конфигурацией.\n" +
                "Искусственный интеллект и машинное обучение: Алгоритмы ИИ постоянно обучаются, улучшая точность подбора: прогнозируют успешность кандидата, анализируют тексты резюме на наличие ключевых компетенций и даже помогают определять оптимальный уровень зарплатных ожиданий для конкретной позиции на рынке.\n" +
                "Безопасность и соответствие требованиям законодательства\n" +
                "Вопрос защиты персональных данных является критически важным. «Нота Юнион» обеспечивает максимальный уровень безопасности:\n" +
                "Все данные хранятся в сертифицированных российских дата-центрах, что гарантирует их полное соответствие 152-ФЗ «О персональных данных».\n" +
                "Применяются современные протоколы шифрования (TLS) как при передаче, так и при хранении информации.\n" +
                "Внедрена многоуровневая система ролевого доступа (RBAC), где права каждого пользователя (рекрутер, руководитель, администратор) строго регламентированы.\n" +
                "Обеспечивается полный аудит всех действий в системе: кто, когда и какие изменения вносил.\n" +
                "Измеримая бизнес-эффективность и ценность внедрения\n" +
                "Инвестиции в «Нота Юнион» окупаются за счет достижения конкретных измеримых результатов:\n" +
                "Сокращение времени подбора на 40-50% за счет автоматизации рутины.\n" +
                "Снижение стоимости найма до 30% благодаря оптимизации расходов на job-площадки и повышению эффективности работы рекрутеров.\n" +
                "Повышение качества найма и снижение процента вылета на испытательном сроке за счет более точной и объективной оценки soft и hard skills.\n" +
                "Улучшение candidate experience, что напрямую влияет на репутацию бренда работодателя и привлекает более квалифицированных специалистов.\n" +
                "Высвобождение времени HR-менеджеров для решения стратегических задач: работы с кадровым резервом, развития программ обучения и мотивации.\n" +
                "Заключение: Стратегический партнер в управлении талантами\n" +
                "«Нота Юнион» — это не просто IT-продукт, а стратегический партнер для отдела персонала и бизнеса в целом. Платформа позволяет трансформировать HR из затратной функции в драйвер роста компании, предоставляя данные для принятия взвешенных управленческих решений. Благодаря своей гибкости, технологической мощи и глубокой проработке процессов, «Нота Юнион» становится центральным узлом и фундаментом современной, цифровой и эффективной HR-инфраструктуры, способной уверенно развиваться в условиях будущих вызовов.";
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    public void cleanUp() {
        userManager.deleteUser(user);
        vacancyManager.deleteVacancy(vacancy);
        sql.getSQLVacancies().addProjectDescription(vacancy.getProject_id_c(), actualProjectDescription);
    }

    @Test
    @AllureId("362")
    @Disabled("Убрано редактирование описания проекта в карточке вакансии(только из справочника)")
    @DisplayName("ТК1. Проверка работы блока \"О проекте\"")
    public void checkBlockAboutProject() {
        descriptionTab.checkValue(PROJECT, project)
                .checkValue(DESCRIPTION, "Описание " + project)
                .openFullProjectDescription()
                .closeFullProjectDescription();
    }

    @Test
    @AllureId("1342")
    @DisplayName("ТК2. Проверка описания вакансии")
    public void checkVacancyDescription() {
        descriptionTab.checkAllFieldVacancy(vacancy);
    }

    @Test
    @AllureId("25480")
    @Disabled("Убрано редактирование описания проекта в карточке вакансии(только из справочника)")
    @DisplayName("ТК3. Проверка изменения значений поля \"О проекте\" в вакансии после изменений в справочнике")
    public void checkValueAboutProjectAfterChangeValueInCatalog() {
        step("Подготовка ТД. Изменение записи проекта", () -> {
            sql.getSQLVacancies().addProjectDescription(vacancy.getProject_id_c(), longProjectDescription);
        });
        step("Проверка отображения полного текста описания проекта", () -> {
            Selenide.refresh();
            vacancyPage.goToTab(DescriptionTab.class)
                    .checkValue(PROJECT, project)
                    .openFullProjectDescription()
                    .checkValue(DESCRIPTION, longProjectDescription)
                    .checkTextAlignment(DESCRIPTION)
                    .checkFieldPadding(DESCRIPTION)
                    .closeFullProjectDescription();
        });
        step("Проверка отображения полного текста описания проекта после его изменения", () -> {
            sql.getSQLVacancies().addProjectDescription(vacancy.getProject_id_c(), "Тестовое значение в начале " + longProjectDescription + " Тестовое значение в конце");
            Selenide.refresh();
            vacancyPage.goToTab(DescriptionTab.class)
                    .checkValue(PROJECT, project)
                    .openFullProjectDescription()
                    .checkValue(DESCRIPTION, "Тестовое значение в начале " + longProjectDescription + " Тестовое значение в конце")
                    .closeFullProjectDescription();
        });
        step("Проверка скрытия описания проекта после его удаления", () -> {
            sql.getSQLVacancies().addProjectDescription(vacancy.getProject_id_c(), null);
            Selenide.refresh();
            vacancyPage.goToTab(DescriptionTab.class)
                    .checkValue(PROJECT, project)
                    .checkEmpty(DESCRIPTION);
        });
    }

    @Test
    @AllureId("53745")
    @Disabled("Убрано редактирование описания проекта в карточке вакансии(только из справочника)")
    @DisplayName("ТК4. Проверка очистки значений блока \"О проекте\" после удаления проекта в карточке редактирования вакансии")
    public void checkCleanValueAboutProjectAfterDeletingProject() {
        step("Подготовка ТД. Изменение записи проекта", () -> {
           sql.getSQLVacancies().addProjectDescription(vacancy.getProject_id_c(), longProjectDescription);
        });
        step("Проверка отображения полного текста описания проекта", () -> {
            Selenide.refresh();
            vacancyPage.goToTab(DescriptionTab.class)
                    .checkValue(PROJECT, project)
                    .openFullProjectDescription()
                    .checkValue(DESCRIPTION, longProjectDescription)
                    .checkTextAlignment(DESCRIPTION)
                    .checkFieldPadding(DESCRIPTION)
                    .closeFullProjectDescription();
        });
        step("Проверка скрытия значений полей проекта после его удаления из вакансии", () -> {
            vacancyPage.clickButton(EDIT_BUTTON, VacancyEditPage.class)
                    .deleteCurrentValueOfDropdown("Проект")
                    .clickSave()
                    .goToTab(DescriptionTab.class)
                    .checkNonData(PROJECT)
                    .checkEmpty(DESCRIPTION);
        });
    }
}

