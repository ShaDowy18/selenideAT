package ru.t1.consulting.talentforce.api.schema.directory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DirectoryAttributesReqModel {

    @Description("Наименование записи в справочнике")
    @JsonProperty("name")
    private String name;

    //-----------------------------Варианты ответов/Вопросы на странице-----------------------------------

    @Description("ID Страницы (выбор из модуля Страница)")
    @JsonProperty("lkk_page_id")
    private String lkkPageId;

    @Description("ID Вопрос (выбор из модуля Вопросы)")
    @JsonProperty("lkk_question_id")
    private String lkkQuestionId;

    @Description("Триггер сохранения записи")
    @JsonProperty("save_trigger")
    private Integer saveTrigger;

    @Description("Триггер событие")
    @JsonProperty("event_trigger")
    private Integer eventTrigger;

    @Description("Триггер id один")
    @JsonProperty("event_trigger_id_one")
    private Integer eventTriggerIdOne;

    @Description("Триггер id два")
    @JsonProperty("event_trigger_id_two")
    private Integer eventTriggerIdTwo;

    @Description("Триггер данные")
    @JsonProperty("text_trigger")
    private Integer textTrigger;

    @Description("Триггер дата-время")
    @JsonProperty("datetime_trigger")
    private Integer datetimeTrigger;

    @Description("Триггер дата")
    @JsonProperty("date_trigger\t")
    private Integer dateTrigger;

    @Description("Позиция вопроса")
    @JsonProperty("sort")
    private Integer sort;

    @Description("Условия вывода")
    @JsonProperty("condition_display")
    private String conditionDisplay;

    @Description("Группа пользователей (вроде линк)")
    @JsonProperty("SecurityGroups")
    private String securityGroups;

    //-----------------------------Страница-----------------------------------

    @Description("ID Пункта меню")
    @JsonProperty("lkk_menu_item_id")
    private String lkkMenuItemId;

    //-----------------------------Вопросы(+ для собеседования)/Пункт меню-----------------------------------

    @Description("Тип ответа")
    @JsonProperty("answer_type")
    private String answerType;

    @Description("Тип вопроса")
    @JsonProperty("question_type")
    private String questionType;

    @Description("Сортировка вопроса внутри типа")
    @JsonProperty("sort_in_type")
    private String sortInType;

    @Description("ID Условия вывода поля (вопросы)")
    @JsonProperty("condition_display_lkk_question")
    private String conditionDisplayLkkQuestion;

    @Description("Связан с полем кандидата (выбор поля из модуля Кандидаты)")
    @JsonProperty("related_from_candidate_field")
    private String relatedFromCandidateField;

    @Description("Флаг обязательности")
    @JsonProperty("required")
    private String required;

    @Description("Скрыть все поля")
    @JsonProperty("hide_all")
    private String hideAll;

    @Description("ID родительского вопроса")
    @JsonProperty("id_parent_question")
    private String idParentQuestion;

    @Description("Маска ввода")
    @JsonProperty("input_mask")
    private String inputMask;

    @Description("Регулярное выражение для валидации")
    @JsonProperty("regex_validation")
    private String regexValidation;

    @Description("Сообщение при ошибке валидации")
    @JsonProperty("validation_erorr_msg")
    private String validationErorrMsg;

    @Description("Тип страницы")
    @JsonProperty("type")
    private String type;

    @Description("Ключ соответствующего модуля (выбор из списка)")
    @JsonProperty("module_key")
    private String moduleKey;

    //-----------------------------Причина открытия вакансии-----------------------------------

    @Description("Показывать свободные штатные единицы")
    @JsonProperty("show_open_manning_unit")
    private Integer showOpenManningUnit;

    @Description("Показывать занятые штатные единицы")
    @JsonProperty("show_close_manning_unit")
    private Integer showCloseManningUnit;

    //-----------------------------для кандидата-----------------------------------

    @Description("Идентификатор записи в справочнике Категория отказов")
    @JsonProperty("hrpac_rejection_categories_id_c")
    private String hrpacRejectionCategoriesIdC;

    //-----------------------------Этапы подбора-----------------------------------

    @Description("Чекбокс Активность")
    @JsonProperty("activity")
    private Integer activity;

    @Description("Обязательность этапа")
    @JsonProperty("required_stage")
    private String requiredStage;

    @Description("Упорядочивание этапа")
    @JsonProperty("required_position")
    private String requiredPosition;

    @Description("Номер позиции")
    @JsonProperty("position_sort")
    private Integer positionSort;

    @Description("Можно массово переводить на этап (1 если можно)")
    @JsonProperty("available_for_mass_transfer")
    private Integer availableForMassTransfer;

    @Description("Разрешено прикрепить к вакансии")
    @JsonProperty("allow_attach_to_vacancy")
    private String allowAttachToVacancy;

    @Description("Проверки при переводе на этап")
    @JsonProperty("checks_transferring_to_a_stage")
    private String checksTransferringToAStage;

    //-----------------------------Источники привлечения-----------------------------------

    @Description("Ссылка на сайт")
    @JsonProperty("site_address")
    private String siteAddress;

    @Description("Идентификатор записи в справочнике Категория источников привлечения")
    @JsonProperty("hrpac_sources_groups_id_c")
    private String hrpacSourcesGroupsIdC;

    //-----------------------------Уровень сложности вакансии-----------------------------------

    @Description("Unknown attribute")
    @JsonProperty("coefficien")
    private Integer coefficien;

    @Description("Ответственный")
    @JsonProperty("assigned_user_id")
    private String assignedUserId;

    @Description("Описание")
    @JsonProperty("description")
    private String description;
}
