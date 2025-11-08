package ru.t1.consulting.talentforce.pages.elements.fields;

import com.codeborne.selenide.*;
import io.qameta.allure.Step;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

import static com.codeborne.selenide.Selenide.*;
import static ru.t1.consulting.talentforce.pages.elements.fields.Field.FieldType.DROPDOWN_SINGLE;

public class DropDownListField extends Field {

    public DropDownListField(SelenideElement elem, FieldType type) {
        super(elem, type);
    }

    public DropDownListField(SelenideElement elem) {
        super(elem, DROPDOWN_SINGLE);
    }

    public DropDownListField(String name, FieldType type) {
        super(name, type);
    }

    public DropDownListField(String name) {
        super(name, DROPDOWN_SINGLE);
    }

    public DropDownListField(SelenideElement parent, String name, FieldType type) {
        super(parent, name, type);
    }

    public DropDownListField(SelenideElement parent, String name) {
        super(parent, name, DROPDOWN_SINGLE);
    }


    @Step("Выбрать значение в выпадающем списке \"{this.name}\"")
    public void select(String option) {
        getSelf().scrollIntoView("{block: \"center\"}").shouldBe(clickable).click();
        getOption(option).shouldBe(clickable).click(ClickOptions.withTimeout(Duration.ofSeconds(3)));
    }

    @Step("Удалить и выбрать значение в выпадающем списке \"{this.name}\"")
    public void clearAndSelect(String option) {
        sleep(500);
        getSelf().scrollIntoView("{block: \"center\"}").shouldBe(clickable).$x("./..//i[contains(@class,'icon-arrow')]").click();
        getOption(option).shouldBe(clickable).scrollIntoView(false).click();
        $x("//div[@x-placement]").shouldNotBe(visible);
    }

    @Step("Выбрать значения в выпадающем списке \"{this.name}\"")
    public void select(List<String> options) {
        getSelf().shouldBe(clickable).scrollIntoView("{block: \"center\"}").click();
        options.forEach(option -> getOption(option).click());
        getSelf().scrollIntoView("{block: \"center\"}").click();
    }

    @Step("Выбрать значение в выпадающем списке \"{option}\"")
    public void selectWithInput(String option) {
        getSelf().scrollIntoView("{block: \"center\"}").shouldBe(clickable);
        getSelf().click(ClickOptions.usingDefaultMethod()).sendKeys(option);
        getSelf().sendKeys(Keys.BACK_SPACE);
        Selenide.sleep(1000);
        getOption(option).hover().click();
    }

    @Step("Выбрать значения в выпадающем списке \"{this.name}\"")
    public void selectWithInput(List<String> options) {
        Selenide.sleep(500);
        //todo проверить на следующем прогоне - будет ли работать
        SelenideElement generalField = getSelf();
        generalField.parent().parent().shouldBe(clickable).click();
        options.forEach(option -> {
            getSelf().sendKeys(option);
            getOption(option).click();
            generalField.sendKeys(Keys.HOME, Keys.chord(Keys.SHIFT, Keys.END), Keys.BACK_SPACE);
        });
        generalField.parent().parent().click();
    }

    @Step("Выбрать значения в выпадающем списке \"{this.name}\"")
    public void selectWithInput(String... options) {
        //todo объединить логику методов selectWithInput
        List.of(options).forEach(option -> {
            getSelf().scrollIntoView("{block: \"center\"}").click();
            $x("//*[normalize-space(text())='" + name + "']//following::input[@class='el-select__input is-big'][1]").sendKeys(option);
            SelenideElement value = $x("//div[@x-placement]//li[normalize-space(.)='" + option.trim() + "']");
            if (!Objects.requireNonNull(value.getAttribute("class")).contains("selected")) {
                if (value.is(visible))
                    value.click();
                else {
                    SelenideElement downloadMore = $x("//div[@x-placement]//span[.=' Загрузить еще ']");
                    if (downloadMore.is(visible)) {
                        downloadMore.click();
                        value.click();
                    }
                }
            }
            getSelf().click();
        });
    }

    @Step("Проверить значения выпадающего списка \"{this.name}\"")
    public void checkValues(List<String> values) {
        getSelf().ancestor(".dropdown-el").click(ClickOptions.withTimeout(Duration.ofSeconds(1)));
        getListValues().shouldHave(CollectionCondition.containExactTextsCaseSensitive(values));
        getSelf().ancestor(".dropdown-el").click();
    }

    @Step("Очистить выпадающий список \"{this.name}\"")
    public void clearDropDownField() {
        getSelf().$x("./following::i[contains(@class, 'close')]").click();
    }

    /**
     * Получить значения выпадающего списка
     */
    private ElementsCollection getListValues() {
        return $$x("//div[@x-placement]//li").shouldBe(CollectionCondition.sizeGreaterThan(0));
    }

    /**
     * Получить значение из выпадающего списка
     */
    private SelenideElement getOption(String option) {
        return $x("//div[@x-placement]//li[.//*[normalize-space(.)='" + option.trim() + "']]").shouldBe(clickable, Duration.ofSeconds(30));
    }
}
