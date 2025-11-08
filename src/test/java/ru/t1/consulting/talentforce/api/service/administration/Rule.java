package ru.t1.consulting.talentforce.api.service.administration;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.http.Cookies;
import io.restassured.response.Response;
import lombok.Getter;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.schema.rule.request.RuleRequestModel;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.util.Map;

/**
 * Класс для создания и редактирования правил
 */

public class Rule extends Path {

    private final Cookies cookies;

    public Rule(UserModel user) {
        super("/index.php");
        cookies = new UserAuthService().getAuthCookie(user);
    }

    /**
     * Метод для создания правила
     *
     * @param user          юзер, под кем будет создано правило
     * @param ruleName      название правила
     * @param module        модуль к котором будет относиться правило
     * @param form          форм-фактор правила
     * @param conditionType тип, к чему будет относиться правило
     * @param conditionName название поля в модуле
     * @param actionType    Тип пользователя, от кого будет скрываться
     * @param operatorType  оператор сравнения
     * @param actionName    наименование Пользователя/Группы/ID Роли
     * @return id правила
     */
    public String createRule(UserModel user, String ruleName,
                             ParentModule module, Form form, ConditionType conditionType, String conditionName,
                             ActionType actionType, ActionOperatorType operatorType, String actionName) {
        RuleRequestModel model = RuleRequestModel.builder()
                .action(Action.SAVE.getValue())
                .assignedUserId(user.getId())
                .name(ruleName)
                .conditionParentModule(module.value)
                .conditionViewName(form.getValue())
                .conditionConditionType(conditionType.getValue())
                .conditionName(conditionName)
                .actionActionType(actionType.getValue())
                .actionOperatorType(operatorType.getValue())
                .actionName(actionName)
                .build();

        @SuppressWarnings("unchecked")
        Map<String, String> formParams = new ObjectMapper().convertValue(model, Map.class);

        Response response = Service.reqBack(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .formParams(formParams)
                .log().all()
                .post(PATH);

        String str = response.getHeader("Location");
        return str.substring(str.indexOf("record=") + 7);
    }

    /**
     * Метод для удаления правила
     *
     * @param ruleId id правила
     */
    public void deleteRule(String ruleId) {
        RuleRequestModel model = RuleRequestModel.builder()
                .record(ruleId)
                .action(Action.DELETE.getValue())
                .build();

        @SuppressWarnings("unchecked")
        Map<String, String> formParams = new ObjectMapper().convertValue(model, Map.class);

        Service.reqBack(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .formParams(formParams)
                .post(PATH);
    }

    @Getter
    public enum ParentModule {
        HRPAC_CANDIDATES("HRPAC_CANDIDATES"),
        HRPAC_VACANCY("HRPAC_VACANCY"),
        HRPAC_CANDIDATES_RESUME("HRPAC_CANDIDATES_RESUME");

        final String value;

        ParentModule(String value) {
            this.value = value;
        }
    }

    @Getter
    public enum Form {
        DETAIL("detail"),
        EDIT("edit");

        final String value;

        Form(String value) {
            this.value = value;
        }
    }

    @Getter
    public enum ConditionType {
        FIELD("field"),
        SUBPANEL("subpanel");

        final String value;

        ConditionType(String value) {
            this.value = value;
        }
    }

    @Getter
    public enum Action {
        SAVE("Save"),
        DELETE("Delete");

        final String value;

        Action(String value) {
            this.value = value;
        }
    }

    @Getter
    public enum ActionType {
        ROLE("role"),
        GROUP("group"),
        FIELD("field"),
        USER("user");

        final String value;

        ActionType(String value) {
            this.value = value;
        }
    }

    @Getter
    public enum ActionOperatorType {
        EQ("="),
        NOT_EQ("!=");

        final String value;

        ActionOperatorType(String value) {
            this.value = value;
        }
    }
}
