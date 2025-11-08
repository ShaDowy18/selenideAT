package ru.t1.consulting.talentforce.pages;

import com.codeborne.selenide.*;
import com.codeborne.selenide.conditions.Enabled;
import com.codeborne.selenide.conditions.Visible;
import com.codeborne.selenide.files.FileFilter;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.TFProject;
import ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar;

import java.io.File;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Objects;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.fail;
import static ru.t1.consulting.talentforce.pages.elements.tabs.MainNavigationSidebar.MainModule.REPORTS;

/**
 * Базовый клас для всех классов страниц
 */
public abstract class BasePage implements TFProject {

    //Для краткости кода и избавления от лишних импортов

    public static final WebElementCondition visible = new Visible();
    public static final WebElementCondition enabled = new Enabled();
    public static final WebElementCondition clickable = and("clickable", visible, enabled);

    static SelenideElement mainSidebar = $x("//div[contains(@class,'navigation shadow')]");
    public SelenideElement loadingMask = $x("//div[@class='el-loading-mask']");
    protected SelenideElement closeIcon = $x(".//div[@class='closeIcon']");

    /**
     * Получение текущего времени "ЧЧ:ММ"
     */
    public static String getTimeNow() {
        return new SimpleDateFormat("HH:mm").format(new Date());
    }

    /**
     * Преобразование строки в дату
     */
    public static LocalDateTime convertStringToLocalDateTime(String date) {
        return LocalDateTime.parse(date);
    }

    /**
     * Преобразование строки в дату в формате
     */
    public static String convertStringToLocalDateTime(String date, String oldFormat, String newFormat) {
        LocalDateTime datetime = LocalDateTime.parse(date, DateTimeFormatter.ofPattern(oldFormat));
        return datetime.format(DateTimeFormatter.ofPattern(newFormat));
    }

    /**
     * Преобразование строки в дату в формате
     */
    public static String convertStringToLocalDateTime(String date, String oldFormat, String newFormat, int timeGap) {
        LocalDateTime datetime = LocalDateTime.parse(date, DateTimeFormatter.ofPattern(oldFormat));
        datetime = datetime.plusHours(timeGap);
        return datetime.format(DateTimeFormatter.ofPattern(newFormat));
    }

    public static String convertDate(Date date, String oldFormat, String newFormat) {
        DateTimeFormatter OLD_FORMATTER = DateTimeFormatter.ofPattern(oldFormat);
        DateTimeFormatter NEW_FORMATTER = DateTimeFormatter.ofPattern(newFormat);
        LocalDate newDate = LocalDate.parse(String.valueOf(date), OLD_FORMATTER);
        return newDate.format(NEW_FORMATTER);
    }

    /**
     * Преобразование ЗП в строку в формате "100 000.00"
     */
    public static String convertSalary(BigDecimal salary) {
        String s = NumberFormat.getCurrencyInstance().format(salary).replace(",", ".");
        return s.substring(0, s.length() - 2);
    }

    public static String convertDate(String date, String oldFormat, String newFormat) {
        DateTimeFormatter OLD_FORMATTER = DateTimeFormatter.ofPattern(oldFormat);
        DateTimeFormatter NEW_FORMATTER = DateTimeFormatter.ofPattern(newFormat);
        LocalDate newDate = LocalDate.parse(date, OLD_FORMATTER);
        return newDate.format(NEW_FORMATTER);
    }

    @Step("Проверить отображение логотипа компании")
    public void checkCompanyLogo() {
        $x("//img[@alt='company_logo']").shouldBe(Condition.visible, Duration.ofSeconds(60));
    }

    public void checkFavicon(boolean newNotification) {
        step("Проверить " + (newNotification ? "отображение" : "отсутствие") + " фавикона непрочитанных уведомлений", () -> {
            WebElementCondition condition = Condition.attributeMatching("href", ".+-dot.+");
            $$x("//link[contains(@id,'icon')]").asFixedIterable()
                    .forEach(el -> el.shouldHave(newNotification ? condition : not(condition)));
        });
    }

    @Step("Открыть панель главного навигационного меню")
    public MainNavigationSidebar openNavigationSidebar() {
        if (Objects.requireNonNull($x("//div[contains(@class,'navigation shadow-lvl-2')]").getAttribute("class")).contains("isClose"))
            $x("//*[@class='company__logo']").hover().click();
        mainSidebar.shouldBe(visible);
        return page(MainNavigationSidebar.class);
    }

    public void getFrame() {
        Selenide.sleep(2000);
        if ($(By.id("iframe")).is(enabled))
            Selenide.switchTo().frame("iframe");
    }

    public <T> T getFrame(Class<T> page) {
        Selenide.sleep(2000);
        if ($(By.id("iframe")).is(enabled))
            Selenide.switchTo().frame("iframe");
        return page(page);
    }

    @Step("Проверить навигационную цепочку модуля {page.title}")
    public BasePage checkBreadCrumbs(PageItems page, String... breadCrumb) {
        $x("//div[@class='module-part']//img[contains(@src,'" + page.img + "')]").shouldBe(visible);
        for (String header : breadCrumb) {
            $x("//*[@class='bread-crumbs']")
                    .shouldHave(text(header));
        }
        return this;
    }

    @Step("Проверить текст под навигационной цепочкой")
    public BasePage checkMessageBelowBreadCrumbs(String... message) {
        for (String mes : message) {
            $$x("//div[@class='secondary-label']//p").find(text(mes)).shouldBe(visible);
        }
        return this;
    }

    public void checkModulePageOpened(MainNavigationSidebar.MainModule module) {
        step("Проверить отображение страницы модуля \"" + module.name + "\"", () -> {
            if (module == MainNavigationSidebar.MainModule.ADMINISTRATOR_PANEL) {
                switchTo().window(1);
                assertThat(webdriver().driver().url()).contains("module=Home");
                $(By.id("pagecontent")).shouldBe(visible);
                closeWindow();
                switchTo().window(0);
            } else {
                handleOtherModules(module);
            }
        });
    }

    private void handleOtherModules(MainNavigationSidebar.MainModule module) {
        SelenideElement generalTitle = $("[class^='bread-crumbs__label']");
        SelenideElement framedTitles = $x("//*[(@class='calendar-filters__title') or " +
                "(@class='report-container__top-title') or (@for='my_requests_advanced')]");

        switch (module) {
            case VACANCIES, CANDIDATES, CALENDAR, REQUESTS, USERS, NOTIFICATIONS ->
                    generalTitle.shouldBe(visible).shouldHave(Condition.text(module.name));
            case COORDINATIONS -> generalTitle.shouldBe(visible).shouldHave(Condition.text("Согласование"));
//            case CHAT_BOT:
//                assertThat(webdriver().driver().url()).contains("module=BOT_MAILINGS");
//                break;
            case DASHBOARD -> generalTitle.shouldBe(visible).shouldHave(Condition.text("Главная"));
            case REPORTS -> {
                getFrame();
                framedTitles.shouldBe(visible).shouldHave(text(REPORTS.name));
                switchTo().defaultContent();
            }
            case CANDIDATES_VERIFICATION ->
                    assertThat(webdriver().driver().url()).contains("module=BOARD_VERIFICATION");

            default -> fail("Неожиданное значение для модуля " + module.name);
        }
    }

    @Step("Проверить отображение информационного сообщение об отсутствии доступа к странице (для oldPage)")
    public void checkMessageAboutAbsenceOfAccessToOldPage() {
        if (!this.getClass().getName().contains("BoardVerificationStagesPage"))
            Selenide.switchTo().frame($x("//iframe[@id='iframe']"));
        $x("//div[@id='pagecontent']").shouldHave(Condition.text("У Вас нет доступа к данной странице. " +
                "Свяжитесь с вашим системным администратором для получения соответствующих прав."));
    }

    @Step("Проверить отображение информационного сообщение об ошибке получения записи")
    public void checkMessageAboutErrorReceivingRecord() {
        $(By.id("content")).shouldHave(Condition
                .text("Ошибка получения записи. Вероятно, эта запись была удалена или у вас недостаточно прав для её просмотра"));
    }

    /**
     * Метод для ввода текста
     */
    protected void editText(SelenideElement webElement, String option) {
        webElement.shouldBe(clickable).scrollIntoView("{block: \"center\"}");
        webElement.click();
        webElement.sendKeys(option);
    }

    @Step("Проверить отображение модуля в меню")
    public BasePage checkModule(String moduleName, boolean expectedVisibility) {
        mainSidebar.hover();
        if (expectedVisibility)
            $$x("//li[normalize-space(@class)='item']").shouldHave(CollectionCondition.containExactTextsCaseSensitive(moduleName));
        else $$x("//li[normalize-space(@class)='item']")
                .asFixedIterable()
                .forEach(el ->
                        assertThat(el.getText()).isNotEqualTo(moduleName));
        return this;
    }

    @Step("Проверить, что отображается заглушка о недоступности модуля")
    public BasePage checkNoAccess() {
        SelenideElement emptyForm = $x("//div[@class='empty__frame']").shouldBe(visible);
        emptyForm.$("h2").shouldBe(text("Доступ ограничен"));
        emptyForm.$("p").shouldHave(text("У Вас нет доступа к данной странице. Если вы уверены, что страница должна быть вам доступна – создайте заявку в"));
        return this;
    }

    @Step("Проверить, что отображается заглушка о недоступности модуля")
    public BasePage checkOldNoAccess() {
        $x("//div[@class='empty__frame']")
                .shouldBe(visible)
                .shouldHave(text("Доступ к данной странице ограничен настройками вашей роли, обратитесь к администратору"));
        return this;
    }

    @Step("Получение ID записи текущей страницы")
    public String getIdFromUrl() {
        String url = WebDriverRunner.url();
        return url.substring(url.lastIndexOf("/") + 1);
    }

    @Step("Получение ID записи текущей страницы")
    public String getIdFromOldUrl() {
        String idPages = WebDriverRunner.url();
        return idPages.substring(idPages.indexOf("record=") + 7);
    }

    public enum PageItems {
        CANDIDATE("Кандидаты", "Users"),
        USERS("Пользователи", "Users"),
        NOTIFICATION("Уведомления", "Notifications");

        public final String title;
        public final String img;

        PageItems(String title, String img) {
            this.title = title;
            this.img = img;
        }
    }

    public static class DownloadFilter implements FileFilter {
        @Override
        public boolean match(File file) {
            return !file.getName().contains("crdownload");
        }

        @Override
        public String description() {
            return null;
        }
    }


}
