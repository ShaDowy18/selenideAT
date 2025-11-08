package ru.t1.consulting.talentforce.tests.ui.LKK.questionnaireSecurity;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.service.candidate.CandidateVacancyApi;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.pages.candidateQuestionnaire.CandidateQuestionnaireDetailViewPage;
import ru.t1.consulting.talentforce.pages.lkk.LKKLoginPage;
import ru.t1.consulting.talentforce.pages.lkk.LKKQuestionnairePage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import java.io.File;
import java.util.Base64;

import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.pages.BasePage.convertDate;
import static ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages.SECURITY;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.SelectionStage.SECURITY_SERVICE;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage.PENDING_VERIFICATION;

@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-4776")
@Priority(PriorityLevel.HIGH)
@Epic("ЛКК")
@Feature("Анкета СБ")
@DisplayName("Заполнение анкеты")
public class QuestionnaireCompleteFillingTest extends BaseTest {

    private final String fileMini = "src/test/resources/file/test_document.docx";
    private UserModel user;
    private CandidateModel candidate;
    private VacancyModel vacancy;
    private String birthDate;
    private String idQuestionnaire;

    @BeforeEach
    @Step("Подготовка тестовых данных")
    public void setUp() {
        step("Проверка процессов СБ", () -> {
            workflowManager.activateWorkflow("Анкета СБ: Перевод анкеты в статус \"Ожидает проверки\"");
        });
        user = userManager.createAdmin();
        candidate = candidateManager.createCandidate();
        vacancy = vacancyManager.createVacancy();
        new CandidateVacancyApi(user).addCandidateToVacancy(candidate.getId(), vacancy.getId());
        candidateManager.setStage(candidate, vacancy, SECURITY_SERVICE);
        idQuestionnaire = sql.getIdCandidateQuestionnaire(candidate.getId(), SECURITY);
        birthDate = convertDate(String.valueOf(candidate.getBirth_date()), "yyyy-MM-dd", "dd.MM.yyyy");
        String pass = new String(Base64.getDecoder().decode(candidate.getPass()));
        open(TestConfig.config.urlLkk());
        page(LKKLoginPage.class).inputLogin(candidate.getLogin())
                .inputPassword(pass)
                .clickLogIn();
    }

    @AfterEach
    @Step("Удаление тестовых данных")
    void cleanUp() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
        vacancyManager.deleteVacancy(vacancy);
    }

    //todo FIX case
    @Test
    @AllureId("664")
    @DisplayName("ТК2. Заполнение всех полей")
    public void questionnaireCompleteFilling() {
        LKKQuestionnairePage questionnaire = page(LKKQuestionnairePage.class);
        step("Проверить предзаполнение полей", () -> {
            questionnaire.checkCurrentPage("Личные данные")
                    .checkValueField("Фамилия", sql.getSQLCandidates().getCandidateByID(candidate.getId()).getLast_name())
                    .checkValueField("Имя", sql.getSQLCandidates().getCandidateByID(candidate.getId()).getFirst_name())
                    .checkValueField("Отчество", sql.getSQLCandidates().getCandidateByID(candidate.getId()).getMiddle_name())
                    .checkValueField("Дата рождения", birthDate)
                    .checkValueField("Гражданство", "RUSSIA");
//                    .checkFieldComplete("Мобильный номер телефона")
//                    .checkValueField("Электронная почта (личная)", candidate.getLogin());
        });

        step("Заполнить страницу \"Личные данные\"", () -> {
            questionnaire
                    .inputValue("Страна", "Россия")
                    .inputValue("Населенный пункт", "Москва")
                    .inputValue("Улица", "Пушкина")
                    .inputValue("Дом", "Колотушкина")
                    .inputValue("Номер/почта/другой контакт", "+12345678901")
                    .inputValue("Удобное время для связи", "Всегда")
//                    .setRadioButton("Вы когда-нибудь меняли фамилию?", "Да")
//                    .inputValue("Укажите Вашу прежнюю фамилию / фамилии, дату и причину изменения", "Автотестов")
//                    .inputValue("Место рождения (как в паспорте)", "Москва")
//                    .setRadioButton("Ваше гражданство", "Не РФ")
//                    .inputValue("Гражданином какой страны Вы являетесь?", "Казахстан")
//                    .setRadioButton("Вы когда-нибудь меняли гражданство?", "Да")
//                    .inputValue("Когда и по какой причине Вы меняли гражданство?", "Свобода выбора")
//                    .inputValue("Серия и номер паспорта", "123 123 123")
//                    .inputDate("Дата выдачи", "20.01.2002", 1)
//                    .inputValue("Место выдачи", "Кремль")
//                    .setRadioButton("Адрес фактического проживания совпадает с адресом регистрации?", "Нет")
//                    .inputValue("Регион", "Москва", 2)
//                    .inputValue("Город/Поселок/Село", "Москва", 2)
//                    .inputValue("Район", "Московский", 2)
//                    .inputValue("Улица", "Пушкина", 2)
//                    .inputValue("Дом", "Колотушкина", 2)
//                    .inputValue("Квартира", "0", 2)
//                    .inputValue("Доп. номер телефона для связи", "8 999 00 99 00")
//                    .inputValue("СНИЛС", "1234567890")
//                    .inputValue("ИНН (узнать свой номер можно на сайте налоговой https://service.nalog.ru/inn.do)", "1234567890")
//                    .setRadioButton("Являетесь ли Вы руководителем или учредителем какой-либо коммерческой структуры?", "Да")
//                    .inputValue("Расскажите подробнее, где и кем", "Царь всея Руси")
//                    .inputValue("Укажите ИНН организации", "0")
//                    .setRadioButton("У Вас есть заграничный паспорт?", "Да")
//                    .inputValue("Номер и серия", "123 123 123")
//                    .inputDate("Дата выдачи", "20.01.2002", 2)
//                    .inputValue("Место выдачи", "Москва", 2)
//                    .inputValue("Ваше отношение к воинской обязанности и воинское звание (при наличии)", "Служу России")
//                    .inputValue("Какой иностранный язык Вы знаете?", "Казахский")
                    //добавить уровень владения языком
                    //  .clickButtonAdd("Знание языков")
                    // .inputValue("Какой иностранный язык Вы знаете?", "Русский", 2)
                    //добавить уровень владения языком
//                    .setRadioButton("Были ли Вы за границей?", "Да")
//                    .inputValue("Страна", "Казахстан")
//                    .inputDate("Начало периода", "20.01.2002", 1)
//                    .inputDate("Конец периода", "20.01.2002", 1)
//                    .inputText("Цель поездки", "кушать", 1)
//                    .clickButtonAdd("Расскажите о Ваших туристических поездках за последний год и/или перечислите Ваши места учебы / работы за границей в течение последних 5 лет")
//                    .inputValue("Страна", "Россиюшка", 2)
//                    .inputDate("Начало периода", "20.01.2002", 2)
//                    .inputDate("Конец периода", "20.01.2002", 2)
//                    .inputText("Цель поездки", "выживание", 2)
//                    .setRadioButton("Возбуждались ли в отношении Вас дела об уголовной, административной или иной ответственности?", "Да")
//                    .inputValue("Когда и за что?", "A.C.A.B")
//                    .setRadioButton("Возбуждались ли в отношении Ваших близких родственников дела об уголовной, административной или иной ответственности?", "Да")
//                    .inputValue("Кто, когда и за что?", "A.C.A.B")
                    .clickNext();
        });

        step("Заполнить страницу \"Образование\"", () -> {
            questionnaire.checkCurrentPage("Образование")
                    .setRadioButton("У Вас есть высшее/незаконченное высшее/сред.техническое/сред.профессиональное образование?", "Да")
                    .inputDate("Дата начала обучения", "20.01.2000", 1)
                    .inputDate("Дата окончания обучения", "20.01.2002", 1)
                    .inputValue("Полное название учебного заведения", "ПТУ №1")
                    .inputValue("Специальность", "кочегар")
                    .inputValue("Форма обучения", "Очная")
                    .inputValue("Квалификация", "Бывалый")
                    .setRadioButton("Обучались ли Вы на специализированных курсах, стажировках, семинарах, в школе или аспирантуре?", "Да")
                    .inputValue("Год окончания", "20.01.2003")
                    .inputValue("Длительность обучения", "6 месяцев")
                    .inputValue("Полное название курсов", "Курс Geekbrains - кочегар")
                    .inputValue("Специальность", "кочегар", 2)
                    .inputValue("Ученая степень, сертификаты", "Бывалый")
                    .clickNext();
        });

        step("Заполнить страницу \"Опыт работы\"", () -> {
            questionnaire.checkCurrentPage("Опыт работы")
                    .inputDate("Дата поступления", "20.01.2002", 1)
                    .inputDate("Дата увольнения", "20.01.2003", 1)
                    .inputValue("Полное название организации, форма собственности", "Жорик Street Food")
                    .inputValue("Вид деятельности организации", "Ресторан Мишлен")
                    .inputValue("Название должности", "ШаурMEN")
                    .inputValue("Заработная плата", "500000")
                    .inputValue("Должностные обязанности", "Готовка")
                    .inputValue("Причина увольнения", "Слишком мало звезд Мишлен")
                    .clickNext();
        });

        step("Заполнить страницу \"Научные труды\"", () -> {
            questionnaire.checkCurrentPage("Научные труды")
                    .inputDate("Дата", "20.01.2003", 1)
                    .inputValue("Описание", "Поварской труд")
                    .inputValue("Фамилия И.О.", candidate.getLast_name())
                    .inputValue("Место работы", "Жорик Street Food")
                    .inputValue("Должность", "ШаурMEN")
                    .inputValue("Телефон", "+12345678901")
                    .clickNext();
        });

        step("Заполнить страницу \"Знание программных продуктов, языков\"", () -> {
            questionnaire.checkCurrentPage("Знание программных продуктов, языков")
                    .setRadioButton("Приходилось работать с программными продуктами?", "Да")
                    .inputValue("Наименование продукта (языка программирования)", "Фортран")
                    .setRadioButton("Знаете ли Вы иностранные языки?", "Да")
                    .inputValue("Язык", "Яганский")
                    .clickNext();
        });

        step("Заполнение блока \"Семья, место жительства\"", () -> {
            questionnaire.checkCurrentPage("Семья, место жительства")
                    .setRadioButton("У Вас есть дети?", "Да")
                    .inputDate("Возраст", "18", 1)
                    .setRadioButton("Имеете ли Вы статус одинокой матери?", "Да")
                    .setRadioButton("Имеются ли у Вас какие-либо ограничения по условиям труда?", "Да")
                    .inputValue("Перечислите, пожалуйста, ограничения по условиям труда", "Мать")
                    .setRadioButton("Имеется ли у Вас инвалидность?", "Да")
                    .inputValue("Страна", "Россия", 1)
                    .inputValue("Почтовый индекс", "777777", 1)
                    .inputValue("Регион", "Москва", 1)
                    .inputValue("Населенный пункт", "Москва", 1)
                    .inputValue("Улица, дом, квартира", "Пушкина, Колотушкина", 1)
                    .inputValue("Страна", "Россия", 2)
                    .inputValue("Почтовый индекс", "777777", 2)
                    .inputValue("Регион", "Москва", 2)
                    .inputValue("Населенный пункт", "Москва", 2)
                    .inputValue("Улица, дом, квартира", "Пушкина, Колотушкина", 2)
                    .uploadDocument(fileMini)
                    .checkDocumentVisible(new File(fileMini).getName(), true)
                    .clickSendQuestionnaire()
                    .checkCurrentPage("Анкета отправлена");
        });
        step("Проверить сохранение анкеты", () -> {
            openPage(user, CandidateQuestionnaireDetailViewPage.class, idQuestionnaire)
                    .checkStageSecurity(PENDING_VERIFICATION)
                    .checkValueFieldQuestionnaire("Годность к службе", "Категория Д", CandidateQuestionnaireDetailViewPage.BlockName.PERSONAL_DATA)
                    .checkValueFieldQuestionnaire("Полное название учебного заведения", "ПТУ №1", CandidateQuestionnaireDetailViewPage.BlockName.EDUCATION)
                    .checkValueFieldQuestionnaire("Полное название организации, форма собственности", "Жорик Street Food", CandidateQuestionnaireDetailViewPage.BlockName.WORK_EXPERIENCE)
                    .openSubPanel("Документы")
                    .checkDocument(String.format("Опросник_%s_" + candidate.getLast_name() + ".docx", 1));
        });
    }
}
