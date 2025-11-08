package ru.t1.consulting.talentforce.api.service.directories.stage;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.http.Cookies;
import lombok.Getter;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.schema.stages.SLAData;
import ru.t1.consulting.talentforce.api.schema.stages.TemplateRequestModel;
import ru.t1.consulting.talentforce.api.schema.stages.UserField;
import ru.t1.consulting.talentforce.api.schema.stages.UserTemplate;
import ru.t1.consulting.talentforce.api.service.user.UserAuthService;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static ru.t1.consulting.talentforce.TFProject.sql;

/**
 * Класс для создания и редактирования шаблонов этапов
 */
public class StageSLA extends Path {

    private final Cookies cookies;

    public StageSLA(UserModel user) {
        super("/index.php");
        cookies = new UserAuthService().getAuthCookie(user);
    }

    /**
     * Добавление SLA к этапу
     *
     * @param templateId ID шаблона этапа подбора
     * @param stageID    ID этапа подбора
     * @param slaFlag    флаг SLA
     * @param slaTime    время SLA в днях
     * @param fields     ответственный {@link UserFields}
     * @param templates  шаблон письма {@link EmailTemplates}
     */
    public void addSLA(String templateId, String stageID, Boolean slaFlag, Integer slaTime, UserFields fields,
                       EmailTemplates templates) {
        TemplateRequestModel model = TemplateRequestModel.builder()
                .data(
                        SLAData.builder()
                                .stageTemplateId(templateId)
                                .stageId(stageID)
                                .enableSla(slaFlag)
                                .slaTime(slaTime)
                                .userTemplates(setTemplate(fields, templates))
                                .userFields(setFields())
                                .build())
                .build();

        Map<String, Object> formParams = new ObjectMapper().convertValue(model, Map.class);
        Service.reqProxy(cookies, RestAssured.baseURI + PATH)
                .relaxedHTTPSValidation()
                .queryParams("module", "STAGE_Templates", "action", "saveSLAData")
                .formParams(formParams)
                .post(PATH);
    }

    private List<UserTemplate> setTemplate(UserFields field, EmailTemplates template) {
        return List.of(UserTemplate.builder()
                .userField(field.name())
                .userLabel(field.getLabel())
                .templateId(template.getTemplateID())
                .templateName(template.getTemplateName())
                .build());
    }

    private List<UserField> setFields() {
        List<UserField> list = new ArrayList<>();
        Arrays.stream(UserFields.values()).iterator().forEachRemaining(
                (e) -> list.add(UserField.builder().userField(String.valueOf(e)).userLabel(e.getLabel()).build()));
        return list;
    }

    @Getter
    public enum UserFields {
        user_id1_c("Директор БЮ/Зам. директора БЮ"),
        user_id_c("Директор проекта/Руководитель проекта "),
        assigned_user_id("Рекрутер"),
        line_manager_id("Линейный руководитель"),
        created_by("Автор");

        private final String label;

        UserFields(String label) {
            this.label = label;
        }
    }

    @Getter
    public enum EmailTemplates {
        change_status("Проверка СБ: Уведомление о смене статуса анкеты кандидата"),
        add_comment("Проверка СБ: Добавление нового комментария");

        private final String templateName;
        private final String templateID;

        EmailTemplates(String templateName) {
            this.templateName = templateName;
            this.templateID = sql.getEmailTemplateId(templateName);
        }
    }
}
