package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard.tabs;

import io.qameta.allure.*;
import org.junit.jupiter.api.*;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.pages.elements.tabs.candidates.CommunicationsTab;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static io.qameta.allure.Allure.step;
import static ru.t1.consulting.talentforce.TFProject.candidateManager;
import static ru.t1.consulting.talentforce.TFProject.userManager;
import static ru.t1.consulting.talentforce.pages.elements.tabs.candidates.CommunicationsTab.MessageBlock.TypeMessage.TELEGRAM;
import static ru.t1.consulting.talentforce.pages.elements.tabs.candidates.CommunicationsTab.MessageBlock.TypeMessage.WHATS_APP;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-1673")
@Priority(PriorityLevel.HIGH)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Вкладки")
@Story("Вкладка \"Коммуникации\"")
public class CommunicationTabTest {

    private UserModel user;
    private CandidateModel candidate;

    @BeforeEach
    public void preparedTD() {
        user = userManager.createAdmin();//todo убрать, когда будет понятно, как ограничивается просмотр сообщений из чат-бота (сейчас не зависит от роли)
        candidate = candidateManager.createCandidate(user.getId());
    }

    @AfterEach
    public void clearTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
    }

    @Test
    @AllureId("467")
    @Tag("Smoke")
    @DisplayName("ТК1. Работа с сабпанелью \"Коммуникации\". С кандидатом велась переписка во всем доступных каналам связи")
    public void communicationSubPanelWithMessages() {
        step("Подготовка ТД", () -> {
            candidateManager.addBotMessage(candidate.getId(), "Имеется спорная точка зрения, гласящая примерно следующее: " +
                    "явные признаки победы институционализации ограничены исключительно образом мышления. Таким образом, " +
                    "дальнейшее развитие различных форм деятельности в значительной степени обусловливает важность дальнейших " +
                    "направлений развития. Не следует, однако, забывать, что постоянное информационно-пропагандистское обеспечение " +
                    "нашей деятельности требует анализа распределения внутренних резервов и ресурсов. А ещё активно развивающиеся " +
                    "страны третьего мира и по сей день остаются уделом либералов, которые жаждут быть рассмотрены исключительно в " +
                    "разрезе маркетинговых и финансовых предпосылок. Прежде всего, перспективное планирование является качественно " +
                    "новой ступенью дальнейших направлений развития.", 0);
            for (int i = 1; i < 20; i++) {
                candidateManager.addBotMessage(candidate.getId(), ("Тестовое сообщение WhatsApp! - " + i), i);
                candidateManager.addTelegramMessage(candidate.getId(), ("Тестовое сообщение Telegram! - " + i), 1, candidate.getCreated_by(), i);
                candidateManager.addTelegramMessage(candidate.getId(), ("Тестовый ответ Telegram! - " + i), 0, candidate.getCreated_by(), i);
            }
        });
        CommunicationsTab communications = openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(CandidateViewPage.Tabs.COMMUNICATIONS)
                .getCommunicationsTab()
                .checkListMessage()
                //- кнопка сортировки сообщений (текст кнопки "Сначала старые") //todo добавить, когда будет реализовано
                //.checkVisibleColorCheckDialog()
                .checkCountMessages(25);
        communications
                .scrollToBeginningMessages(59)
                .scrollToMessages(59) // для корректного скролла, убрать после исправления дефекта HRCRM-10254
                .scrollToMessages(1)
                .checkCountMessages(59);
        communications
                .scrollToMessages(1)
                .getMessage(1);
        communications
                .scrollToMessages(25)
                .getMessage("Тестовое сообщение WhatsApp! - 1")
                .checkMessage(WHATS_APP);
        communications
                .getMessage("Тестовый ответ Telegram! - 1")
                .checkMessage(TELEGRAM);

//todo дописать (нереализованный функционал)
//9
//- Проверить, что отображается кнопка "Удаление сообщения"
//- нажать на кнопку "Удаление сообщения"
//- подтвердить удаление сообщения нажатием кнопки "ОК"
//9.1
//- отображается окно подтверждения действия
//- сообщение удалено
//Нажать на кнопку сортировки (-Отображаются сообщения, отсортированные по дате создания)
    }

    @Test
    @AllureId("968")
    @DisplayName("ТК2. Работа с сабпанелью \"Коммуникации\". Переписка с кандидатом отсутствует")
    public void communicationSubPanelWithoutMessages() {
        step("Подготовка ТД", () -> candidateManager.deleteBotMessage(candidate.getId()));
        openPage(user, CandidateViewPage.class, candidate.getId())
                .goToTab(CandidateViewPage.Tabs.COMMUNICATIONS)
                .getCommunicationsTab()
                .checkNoMessage();
    }
}
