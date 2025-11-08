package ru.t1.consulting.talentforce.pages;

import com.codeborne.selenide.SelenideElement;
import com.codeborne.selenide.WebDriverRunner;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import ru.t1.consulting.talentforce.utils.annotation.Page;
import ru.t1.consulting.talentforce.utils.annotation.Title;

import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.executeJavaScript;

/**
 * Класс для работы с тестовым резюме кандидата на hh.ru
 */

@Title(name = "Резюме HH")
@Page(url = "https://ryazan.hh.ru/applicant/resumes/view?resume=4e78519aff092886b70039ed1f4f3351457346")
public class HHruEmployeePage extends BasePage {

    SelenideElement mainLogo = $(By.xpath("//div[@class='supernova-logo supernova-logo_inversed supernova-logo_hh-ru']"));

    SelenideElement log_in = $(By.xpath("//a[@data-qa='login']"));

    SelenideElement remember_log = $(By.xpath("//span[text()='Запомнить']"));

    SelenideElement loginHHru = $(By.xpath("//input[@data-qa='login-input-username']"));

    SelenideElement passwordHHru = $(By.xpath("//input[@data-qa='login-input-password']"));

    SelenideElement buttonSubmit = $(By.xpath("//button[@data-qa='account-login-submit']"));

    SelenideElement search = $(By.xpath("//input[@data-qa='employer-index-search-input']"));

    SelenideElement findButton = $(By.xpath("//button[@data-qa='employer-index-search-submit']"));

    SelenideElement resumeHeader = $(By.xpath("//h2[@data-qa='resume-personal-name']"));

    SelenideElement fullNameCandidate = $(By.xpath("//div[@id=\"HH-React-Root\"]//h2[@data-qa='resume-personal-name']"));

    SelenideElement naviPanel = $(By.xpath("//div[@id=\"HH-React-Root\"]"));
    // локатор на странице без авторизации
    SelenideElement log_in_New = $(By.xpath("//a[@data-qa='login']"));
    // локатор на странице без авторизации
    SelenideElement headerResume = $(By.xpath("//*[@id=\"HH-React-Root\"]//div[@class='resume-header-title']"));
    // локатор на странице без авторизации
    SelenideElement searchCandidates = $(By.xpath("//input[@placeholder='Поиск по резюме и навыкам']"));
    // локатор на странице без авторизации
    SelenideElement searchButton = $(By.xpath("//button[@type='submit']"));
    // локатор на странице без авторизации
    SelenideElement resumePhoto = $(By.xpath("//div[@class='resume-userpic__default-wrapper']"));

    SelenideElement logo = $(By.xpath("//html[@class='desktop']//a[@class='supernova-logo-wrapper']")); // локатор на странице без авторизации

    SelenideElement candidateFio = $(By.xpath("//h2[@data-qa='resume-personal-name']/span")); //ФИО кандидата

    SelenideElement candidateGender = $(By.xpath("//span[@data-qa='resume-personal-gender']")); //Пол кандидата

    SelenideElement candidateLocation = $(By.xpath("//span[@data-qa='resume-personal-address']")); //Локация кандидата

    SelenideElement candidatePosition = $(By.xpath("//span[@data-qa='resume-block-title-position']/span")); //Специальность/должность кандидата

    SelenideElement candidateWorkExperience = $(By.xpath("//span[text()='Опыт работы ']/..")); //Опыт работы кандидата

    SelenideElement candidateLastWork = $(By.xpath("(//div[@data-qa='resume-block-experience-position']/preceding-sibling::div[contains(@class,'bloko-text')])[1]")); //Последнее место работы кандидата

    SelenideElement candidateLastPosition = $(By.xpath("(//div[@data-qa='resume-block-experience-position'])[1]")); //Последняя должность кандидата

    SelenideElement candidateSalary = $(By.xpath("//span[contains(@class,'salary')]")); //Ожидаемая зарплата кандидата

    SelenideElement candidatePhone = $(By.xpath("//div[@data-qa='resume-contacts-phone']/span[2]")); //Номер телефона кандидата

    SelenideElement candidateEmail = $(By.xpath("//div[@data-qa='resume-contact-email']/a/span")); //Email кандидата

    SelenideElement candidateBirthday = $(By.xpath("//span[@data-qa='resume-personal-birthday']")); //Дата рождения кандидата

    SelenideElement candidateAge = $(By.xpath("//span[@data-qa='resume-personal-age']/span")); //Возраст кандидата


    @Step("Авторизация на сайте")
    public HHruEmployeePage loginHHru(final String log, final String passw) {
        log_in.click();
        remember_log.click();
        loginHHru.click();
        loginHHru.sendKeys(log);
        passwordHHru.click();
        passwordHHru.sendKeys(passw);
        buttonSubmit.click();
        return this;
    }

    @Step("Поиск кандидата на сайте")
    public HHruEmployeePage searchCandidateHHru(final String position) {
        search.click();
        editText(search, position);
        findButton.click();
        String chooseCandidateXpath = "//div[@data-qa='resume-serp__resume']//a[contains(text(), '%s')]";
        SelenideElement candidate = $(By.xpath(String.format(chooseCandidateXpath, position)));
        candidate.click();
        return this;
    }

    @Step("Получить \"ФИО\" канидата")
    public List<String> getCandidateFIO() {
        List<String> list = new ArrayList<>();
        list.add(candidateFio.getText().split(" ")[0]); // Фамилия
        list.add(candidateFio.getText().split(" ")[1]); // Имя
        list.add(candidateFio.getText().split(" ")[2]); // Отчество
        return list;
    }

    @Step("Изменить ФИО кандидата через код страницы")
    public HHruEmployeePage setCandidateFIO(String fio) {
        executeJavaScript("arguments[0].innerText = '" + fio + "'", candidateFio);
        return this;
    }

    @Step("Получить \"Пол\" канидата")
    public String getGenderCandidate() {
        return candidateGender.getText();
    }

    @Step("Получить \"Город\" канидата")
    public String getCandidateLocation() {
        return candidateLocation.getText();
    }

    @Step("Изменить Локацию кандидата через код страницы")
    public HHruEmployeePage setCandidateLocation(String location) {

        executeJavaScript("arguments[0].innerText = '" + location + "'", candidateLocation);
        return this;
    }

    @Step("Получить \"Спецальность\" канидата")
    public String getCandidateSpeciality() {
        return candidatePosition.getText();
    }

    @Step("Получить \"Опыт работы\" канидата")
    public String getCandidateWorkExperience() {
        return candidateWorkExperience.getText().substring(12);
    }

    @Step("Получить \"Последнее место работы\" канидата")
    public String getCandidateLastWork() {
        return candidateLastWork.getText();
    }

    @Step("Получить \"Последняя должность\" канидата")
    public String getCandidateLastPosition() {
        return candidateLastPosition.getText();
    }

    @Step("Поулчить \"URL\" кандидата")
    public String getResumeURL() {
        return WebDriverRunner.getWebDriver().getCurrentUrl();
    }

    @Step("Поулчить \"Номер телефона\" кандидата")
    public String getPhoneNumber() {
        return candidatePhone.getText();
    }

    @Step("Поулчить \"Зарпалата\" кандидата")
    public String getCandidateSalary() {
        return candidateSalary.getText().split(" ")[0].replaceAll("[\\s]", "");
    }

    @Step("Изменить Должность кандидата через код страницы")
    public HHruEmployeePage setCandidatePosition(String position) {
        executeJavaScript("arguments[0].innerText = '" + position + "'", candidatePosition);
        return this;
    }

    @Step("Изменить Пол кандидата через код страницы")
    public HHruEmployeePage setCandidateGender(String gender) {
        executeJavaScript("arguments[0].innerText = '" + gender + "'", candidateGender);
        return this;
    }

    @Step("Изменить Пол кандидата через код страницы")
    public HHruEmployeePage setCandidatePhone(String phone) {

        executeJavaScript("arguments[0].innerText = '" + phone + "'", candidatePhone);
        return this;
    }

    @Step("Изменить Дату рождения кандидата через код страницы")
    public HHruEmployeePage setCandidateBirthday(String date) {

        executeJavaScript("arguments[0].innerText = '" + date + "'", candidateBirthday);
        return this;
    }

    @Step("Изменить возраст кандидата через код страницы")
    public HHruEmployeePage setCandidateAge(String age) {

        executeJavaScript("arguments[0].innerText = '" + age + "'", candidateAge);
        return this;
    }

    @Step("Изменить навык кандидата")
    public HHruEmployeePage setSkill(String nameSkill) {
        SelenideElement element = $(By.xpath("//div[@class='bloko-tag-list']/div"));

        executeJavaScript("arguments[0].innerHTML = '<div class=\"bloko-tag bloko-tag_inline bloko-tag_countable\" data-qa=\"bloko-tag bloko-tag_inline\">" +
                "<span class=\"bloko-tag__section bloko-tag__section_text\" data-qa=\"bloko-tag__text\"><span>" + nameSkill + "</span></span><button type=\"button\" " +
                "class=\"bloko-tag-button bloko-tag-button_increase\" data-qa=\"bloko-tag__increase\"><span class=\"bloko-icon-dynamic\">" +
                "<span class=\"bloko-icon bloko-icon_plus bloko-icon_initial-inverted\"></span></span></button></div>'", element);
        return this;
    }

    @Step("Сохранить инфо кандидата на странице HH.RU")
    public List<String> saveCandidateInfo(List<String> candidateInfo) {
        candidateInfo.add(getCandidateFIO().get(0));
        candidateInfo.add(getCandidateFIO().get(1));
        candidateInfo.add(getCandidateFIO().get(2));
        candidateInfo.add(getGenderCandidate());
        candidateInfo.add(getCandidateLocation());
        candidateInfo.add(getCandidateSpeciality());
        candidateInfo.add(getCandidateWorkExperience());
        candidateInfo.add(getCandidateLastWork());
        candidateInfo.add(getCandidateLastPosition());
        // candidateInfo.add(getCandidateSalary());
        candidateInfo.add(getResumeURL());
        candidateInfo.add(getPhoneNumber());
        return candidateInfo;
    }

}
