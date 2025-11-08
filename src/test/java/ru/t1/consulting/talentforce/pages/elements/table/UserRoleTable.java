package ru.t1.consulting.talentforce.pages.elements.table;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import lombok.Getter;

public class UserRoleTable extends Table {

    public int currentRowIndex;

    public UserRoleTable(SelenideElement self) {
        super(self);
    }

    public UserRoleTable checkValue(RoleTableColumn column, String expectedValue) {
        checkValue(column.getName(), currentRowIndex, expectedValue);
        return this;
    }

    @Step("Удалить роль {roleName}")
    public UserRoleTable deleteRole(String roleName) {
        getRow(roleName).last().$x(".//button/span").click();
        return this;
    }


    @Getter
    public enum RoleTableColumn {
        NAME("Название"),
        DESCRIPTION("Описание");

        private final String name;

        RoleTableColumn(String name) {
            this.name = name;
        }
    }
}
