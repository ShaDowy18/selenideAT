package ru.t1.consulting.talentforce.tests.ui.candidates.candidateCard;

import io.qameta.allure.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import ru.t1.consulting.talentforce.db.model.CandidateModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.candidates.CandidateViewPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;
import ru.t1.consulting.talentforce.utils.extentions.UiTestExtension;

import static io.qameta.allure.Allure.parameter;
import static ru.t1.consulting.talentforce.steps.LoginSteps.openPage;

@Ui
@Owner("atsurupa")
@TmsLink("HRCRM-2104")
@Priority(PriorityLevel.MEDIUM)
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Средства связи")
@Story("Негативные проверки. Редактирование средств связи из карточки кандидата")
public class EditingMeansOfCommunicationNegativeTest extends BaseTest {

    private UserModel user;
    private CandidateModel candidate;

    @BeforeEach
    public void prepareTD() {
        user = userManager.createUser(UiTestExtension.idRoleAutoRecruiter);
        candidate = candidateManager.createCandidate();
    }

    @AfterEach
    public void deleteTD() {
        userManager.deleteUser(user);
        candidateManager.deleteCandidate(candidate);
    }

    @ParameterizedTest(name = " - {0}")
    @AllureId("636")
    @CsvSource(value = {"Почта, test.com, Введенный email указан некорректно"
            , "Телефон, +123, Номер должен содержать как минимум 7 цифр",
            "Сайт, test, Введен некорректный URL адрес"
    })
    @DisplayName("ТК. Проверка негативных значений при редактировании средств связи кандидата")
    public void candidateLocationInRequiredBottomStage(String contact, String value, String message) {
        parameter("Контакт", contact);
        openPage(user, CandidateViewPage.class, candidate.getId())
                .addContact()
                .checkContactsWindow()
                .clickAddNewContact()
                .addNewContactWithoutValue(contact)
                //.clickButtonReady() //валидация до нажатия на кнопку "Готово", после нажатия поп-ап закрывается без сохранения
                .checkEmptyError()
                .inputValueCommunication(value)
                //.clickButtonReady()
                .checkValidation()
                .checkLabelCommunicationInputError(message);
    }
}
