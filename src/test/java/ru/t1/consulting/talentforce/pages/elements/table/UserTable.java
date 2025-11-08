package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;
import ru.t1.consulting.talentforce.db.model.UserModel;

import static com.codeborne.selenide.Selenide.$x;

public class UserTable extends Table {

    public int currentRowIndex;

    public UserTable(SelenideElement self) {
        super(self);
    }


    /**
     * Получить модель первого пользователя в списке
     */
    public UserModel getFirstUser() {
        currentRowIndex = 0;
        String login = getValue(0, "Логин");
        return sql.getSQLUsers().getUserByUserName(login);
    }

    @Step("Проверить кликабельность кнопки \"Настройка столбцов\"")
    public UserTable checkButtonColumnsSettings() {
        $x("//div[@class='table-settings__button']/button").shouldBe(clickable);
        return this;
    }

    @Step("Проверить поле {column} таблицы, ожидается - {expectedValue}")
    public UserTable checkValue(UserTableColumn column, String expectedValue) {
        checkValue(column.getName(), currentRowIndex, expectedValue);
        return this;
    }


    @Getter
    public enum UserTableColumn {
        USER("Пользователь", "last_name, ' ', first_name"),
        LOGIN("Логин", "user_name"),
        MAIN_ROLE("Основная роль", "role_user_id"),
        STATUS("Статус", "status"),
        POSITION("Должность", "title"),
        EMAIL("Почта", ""),
        PHONE("Телефон", "phone"),
        USER_TYPE("Тип пользователя", "is_admin");

        private final String name;
        private final String dbName;

        UserTableColumn(String name, String dbName) {
            this.name = name;
            this.dbName = dbName;
        }
    }
}
