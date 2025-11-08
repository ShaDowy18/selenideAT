package ru.t1.consulting.talentforce.tests.ui.LKK.questionnaireSecurity;


import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.pages.lkk.LKKLoginPage;
import ru.t1.consulting.talentforce.tests.BaseTest;
import ru.t1.consulting.talentforce.utils.annotation.Priority;
import ru.t1.consulting.talentforce.utils.annotation.PriorityLevel;
import ru.t1.consulting.talentforce.utils.annotation.Ui;

import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;


@Ui
@Owner("slavrentev")
@TmsLink("HRCRM-5230")
@Priority(PriorityLevel.LOW)
@Epic("ЛКК")
@Feature("Анкета СБ")
@DisplayName("Негативные проверки")
@Story("Вход в ЛКК с некорректными значениями")
public class NegativeCheckAtTheEnterToLKKTest extends BaseTest {

    @Test
    @AllureId("269")
    @DisplayName("ТК. Вход в ЛКК с некорректными значениями")
    public void negativeChecksAtTheEntranceToTheLCC() {
        step("Пустые логин и пароль => Клик \"Войти\"", () -> {
            open(TestConfig.config.urlLkk());
            page(LKKLoginPage.class).clickLogIn();
            page(LKKLoginPage.class).checkFieldHighlighting("Логин")
                    .checkFieldHighlighting("Пароль")
                    .checkErrorMessage("Ошибка в логине или пароле, отправить новый пароль");
            refreshPage();
        });

        step("Некорректные логин и пароль => Клик \"Войти\"", () -> {
            page(LKKLoginPage.class).inputLogin("ываорываы223123")
                    .inputPassword("кенгшдыав")
                    .clickLogIn();
            page(LKKLoginPage.class).checkFieldHighlighting("Логин")
                    .checkFieldHighlighting("Пароль")
                    .checkErrorMessage("Ошибка в логине или пароле");
            refreshPage();
        });

        step("Пустой логин => Клик \"Отправить на почту одноразовый пароль для входа\"", () -> {
            page(LKKLoginPage.class)
                    .clickSendOneTimePassword()
                    .checkAlertMessage("Для отправки разового пароля необходимо заполнить поле ввода логина");
            refreshPage();
        });

        step("Некорректный логин => Клик \"Отправить на почту одноразовый пароль для входа\"", () -> {
            page(LKKLoginPage.class)
                    .inputLogin("выраоылва")
                    .clickSendOneTimePassword()
                    .checkAlertMessage("Проверьте введенные данные и попробуйте еще раз");
            refreshPage();
        });

        step("Снят чек-бокс на обработку данных => Клик \"Войти\"", () -> {
            page(LKKLoginPage.class)
                    .inputLogin("ываорываы223123")
                    .inputPassword("кенгшдыав")
                    .setCheckBoxConsentToProcessing(false)
                    .clickLogIn();
            page(LKKLoginPage.class)
                    .checkErrorMessage("Для продолжения необходимо согласие на обработку");
        });
    }
}
