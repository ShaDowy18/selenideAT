package ru.t1.consulting.talentforce.api.schema.directory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.utils.extentions.jackson.JsonOffsetDateTime;

import java.time.OffsetDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DirectoryAttributesRespModel extends DirectoryAttributesReqModel {

    @Description("Дата создания записи")
    @JsonProperty("date_entered")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeZoneS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeZoneD.class)
    private OffsetDateTime dateEntered;

    @Description("Дата изменения записи")
    @JsonProperty("date_modified")
    @JsonSerialize(using = JsonOffsetDateTime.IsoDateTimeZoneS.class)
    @JsonDeserialize(using = JsonOffsetDateTime.IsoDateTimeZoneD.class)
    private OffsetDateTime dateModified;

    @Description("Идентификатор пользователя, вносившего изменения")
    @JsonProperty("modified_user_id")
    private String modifiedUserId;

    @Description("Имя и Фамилия пользователя, вносившего изменения")
    @JsonProperty("modified_by_name")
    private String modifiedByName;

    @Description("ID пользователя, создавшего запись")
    @JsonProperty("created_by")
    private String createdBy;

    @Description("Имя и Фамилия пользователя")
    @JsonProperty("created_by_name")
    private String createdByName;

    @Description("Описание")
    @JsonProperty("description")
    private String description;

    @Description("Флаг удаления записи")
    @JsonProperty("deleted")
    private int deleted;

    @Description("ID рекрутера (\"1\" для Administrator Admin)")
    @JsonProperty("assigned_user_id")
    private String assignedUserId;

    @Description("Имя и Фамилия пользователя, связано с assigned_user_id")
    @JsonProperty("assigned_user_name")
    private String assignedUserName;

    @Description("Модуль сбора данных (возможно линк)")
    @JsonProperty("hrpac_data_collection_module")
    private String hrpacDataCollectionModule;

    @Description("Вопрос")
    @JsonProperty("lkk_question_name")
    private String lkkQuestionName;

    //-----------------------------Вопросы-----------------------------------

    @Description("Условия вывода поля (вариант ответа)")
    @JsonProperty("condition_display_name")
    private String conditionDisplayName;

    @Description("Условия вывода поля (вопросы)")
    @JsonProperty("condition_display_lkk_question_name")
    private String conditionDisplayLkkQuestionName;

    @Description("Родительский вопрос")
    @JsonProperty("parent_question")
    private String parentQuestion;

    //-----------------------------Вопросы на странице-----------------------------------

    @Description("Страница")
    @JsonProperty("lkk_page")
    private String lkkPage;

    @Description("Вопрос")
    @JsonProperty("lkk_question")
    private String lkkQuestion;

    //-----------------------------Вопросы для собеседования-----------------------------------

    @Description("ID Навык")
    @JsonProperty("skill_id")
    private String skillId;

    @Description("Навык")
    @JsonProperty("skill_name")
    private String skillName;

    @Description("Варианты ответов (массив)")
    @JsonProperty("ir_answer_options")
    private String irAnswerOptions;

    //-----------------------------Этапы подбора-----------------------------------

    @Description("Наименование категории отказа")
    @JsonProperty("category_id")
    private String categoryId;

    @Description("Наименование категории отказа")
    @JsonProperty("selection_stage_actions")
    private SelectionStageActions selectionStageActions;

    //-----------------------------Источники привлечения-----------------------------------

    @Description("Наименование записи в справочнике Категория источников привлечения")
    @JsonProperty("group_name")
    private String groupName;

    //-----------------------------Страница-----------------------------------

    @Description("Пункт меню")
    @JsonProperty("lkk_menu_item_name")
    private String lkkMenuItemName;
}
