package ru.t1.consulting.talentforce.utils.extentions;

import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.FileDownloadMode;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.qameta.allure.selenide.AllureSelenide;
import io.qameta.allure.selenide.LogType;
import lombok.SneakyThrows;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.openqa.selenium.UnexpectedAlertBehaviour;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.CapabilityType;
import org.openqa.selenium.remote.DesiredCapabilities;
import ru.t1.consulting.talentforce.api.service.administration.Recovery;
import ru.t1.consulting.talentforce.api.service.administration.Role;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.util.List;
import java.util.Map;
import java.util.logging.Level;

import static com.codeborne.selenide.Selenide.closeWebDriver;
import static org.junit.jupiter.api.extension.ExtensionContext.Namespace.GLOBAL;
import static ru.t1.consulting.talentforce.TFProject.sql;
import static ru.t1.consulting.talentforce.TFProject.userManager;

public class UiTestExtension implements BeforeAllCallback, AfterEachCallback, AfterAllCallback {

    public static String nameRoleAutoRecruiter = "AT_Recruiter";
    public static String idRoleAutoRecruiter;
    public static UserModel adminAT;
    private static boolean started = false;

    @SneakyThrows
    @Override
    public void beforeAll(ExtensionContext extensionContext) {
        synchronized (UiTestExtension.class) {
            if (!started) {
                started = true;
                DesiredCapabilities capabilities = new DesiredCapabilities();
                capabilities.setCapability("selenoid:options", Map.of(
                        "name", "AT TF",
                        "enableVNC", TestConfig.config.enableVNC(),
                        "enableVideo", TestConfig.config.enableVideo(),
                        "env", List.of("LANG=ru_RU.UTF-8", "LANGUAGE=ru:en", "LC_ALL=ru_RU.UTF-8")
                ));

                if (TestConfig.config.selenoidUrl() != null) {
                    Configuration.remote = TestConfig.config.selenoidUrl();
                    Configuration.browserVersion = TestConfig.config.browserVersion();
                } else {
                    Configuration.browser = TestConfig.config.browser();
                    Configuration.browserVersion = TestConfig.config.browserVersion();
                }

                if (TestConfig.config.browser().equals("chrome")) {
                    ChromeOptions options = new ChromeOptions();
                    options.addArguments("--disable-gpu");
                    capabilities.setCapability(ChromeOptions.CAPABILITY, options);
                    capabilities.setCapability(CapabilityType.UNHANDLED_PROMPT_BEHAVIOUR, UnexpectedAlertBehaviour.IGNORE);
                }
                Configuration.browserSize = "1980x1000";
                Configuration.fileDownload = FileDownloadMode.FOLDER;
                Configuration.timeout = TestConfig.config.timeout();
                Configuration.pageLoadTimeout = TestConfig.config.pageLoadTimeout();
                Configuration.baseUrl = TestConfig.config.url();
                Configuration.savePageSource = true;
                Configuration.headless = TestConfig.config.headless();

                Configuration.remoteReadTimeout = 5000;
                Configuration.browserCapabilities = capabilities;

                SelenideLogger.addListener("AllureSelenide", new AllureSelenide().screenshots(true).savePageSource(true).includeSelenideSteps(false).enableLogs(LogType.BROWSER, Level.WARNING));
                extensionContext.getRoot().getStore(GLOBAL).put("beforehookUi", this);

                //временное решение
                String roleId = sql.getIDUserRole(nameRoleAutoRecruiter);
                idRoleAutoRecruiter = roleId == null ? userManager.createRole(nameRoleAutoRecruiter) : roleId;
                adminAT = userManager.createAdmin();
                new Role(adminAT).commonRole(idRoleAutoRecruiter);
                new Recovery(adminAT).clearRedisCache();
            }
        }
    }

    @Override
    public void afterAll(ExtensionContext extensionContext) {
        userManager.deleteUser(adminAT);
    }

    @Override
    public void afterEach(ExtensionContext extensionContext) {
        new UserAuthService().clearCookie();
        closeWebDriver();
    }
}
