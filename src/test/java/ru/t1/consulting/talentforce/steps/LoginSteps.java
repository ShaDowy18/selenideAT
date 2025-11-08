package ru.t1.consulting.talentforce.steps;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.WebDriverRunner;
import io.restassured.http.Cookies;
import lombok.SneakyThrows;
import org.openqa.selenium.Cookie;
import ru.t1.consulting.talentforce.TFProject;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.pages.LoginPage;
import ru.t1.consulting.talentforce.utils.annotation.BackPage;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.ProxyPage;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.text.MessageFormat;
import java.util.Set;
import java.util.stream.Collectors;

import static com.codeborne.selenide.Selenide.open;
import static com.codeborne.selenide.Selenide.page;
import static io.qameta.allure.Allure.step;

public class LoginSteps implements TFProject {


    private static void loginWithCookie(UserModel user) {
        try {
            // Инициализируем WebDriver
            Selenide.open("/");
            WebDriverRunner.getWebDriver().manage().deleteAllCookies();
            // Получаем куки с помощью UserAuthService
            UserAuthService authService = new UserAuthService();
            Cookies cookies = authService.getAuthCookie(user);

            // Проверяем, что куки были получены
            if (cookies == null) {
                throw new RuntimeException("Не удалось получить куки для пользователя: " + user.getUser_name());
            }
            Set<Cookie> seleniumCookies = cookies.asList().stream()
                    .map(rc -> new Cookie(
                            rc.getName(),
                            rc.getValue(),
                            rc.getDomain(),
                            rc.getPath(),
                            rc.getExpiryDate()
                    ))
                    .collect(Collectors.toSet());

            // Добавляем куки в браузер
            for (Cookie cookie : seleniumCookies) {
                WebDriverRunner.getWebDriver().manage().addCookie(cookie);
            }

        } catch (Exception e) {
            throw new RuntimeException("Ошибка при авторизации через куки: " + e.getMessage());
        }
    }

    private static void loginWithUi(UserModel user) {
        step("Открыть страницу авторизации: " + TestConfig.config.url(), () -> open(TestConfig.config.url()));
        page(LoginPage.class)
                .login(user);
    }

    /**
     * Открытие страницы по url
     */
    @SneakyThrows
    public static <T> T openUrl(String relativePath, Class<T> pageClass) {
        String baseUrl = TestConfig.config.url();
        if (pageClass.isAnnotationPresent(ProxyPage.class))
            baseUrl = TestConfig.config.urlProxy();
        if (pageClass.isAnnotationPresent(BackPage.class)) {
            baseUrl = TestConfig.config.urlBack();
        }
        if (!relativePath.startsWith("/") && !baseUrl.endsWith("/")) {
            relativePath = "/" + relativePath;
        } else if (relativePath.startsWith("/") && baseUrl.endsWith("/")) {
            relativePath = relativePath.replaceFirst("/", "");
        }
        final String url = baseUrl + relativePath;
        step("Перейти на страницу: " + pageClass.getAnnotation(Title.class).name() + " (" + url + ")", () -> open(url));
        return page(pageClass);
    }

    public static <T> T openPage(Class<T> pageClass, String... parameters) {
        if (parameters.length == 0) {
            parameters = new String[1];
            parameters[0] = "";
        }
        return openUrl(MessageFormat.format(pageClass.getAnnotation(Page.class).url(), (Object[]) parameters), pageClass);
    }

    public static <T> T openPage(UserModel user, Class<T> pageClass, String... parameters) {
        return openPage(false, user, pageClass, parameters);
    }

    public static <T> T openPage(boolean loginWithCookie, UserModel user, Class<T> pageClass, String... parameters) {
        step("Авторизация", () -> {
            if (loginWithCookie) {
                loginWithCookie(user);
            } else {
                loginWithUi(user);
            }
        });
        return openPage(pageClass, parameters);
    }
}
