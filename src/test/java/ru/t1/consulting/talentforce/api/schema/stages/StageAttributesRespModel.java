package ru.t1.consulting.talentforce.api.schema.stages;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import jdk.jfr.Description;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.utils.extentions.jackson.JsonOffsetDateTime;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class StageAttributesRespModel {

    @Description("Наименование этапа")
    @JsonProperty("name")
    private String name;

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

    @Description("Триггер сохранения записи")
    @JsonProperty("save_trigger")
    private String saveTrigger;

    @Description("Триггер события")
    @JsonProperty("event_trigger")
    private String eventTrigger;

    @Description("Триггер id 1")
    @JsonProperty("event_trigger_id_one")
    private String eventTriggerIdOne;

    @Description("Триггер id 2")
    @JsonProperty("event_trigger_id_two")
    private String eventTriggerIdTwo;

    @Description("Триггер данные")
    @JsonProperty("text_trigger")
    private String textTrigger;

    @Description("Триггер дата время")
    @JsonProperty("datetime_trigger")
    private String datetimeTrigger;

    @Description("Триггер дата")
    @JsonProperty("date_trigger")
    private String dateTrigger;

    @Description("")
    @JsonProperty("created_by_link")
    private String createdByLink;

    @Description("")
    @JsonProperty("modified_user_link")
    private String modifiedUserLink;

    @Description("ID рекрутера (\"1\" для Administrator Admin)")
    @JsonProperty("assigned_user_id")
    private String assignedUserId;

    @Description("Имя и Фамилия пользователя, связано с assigned_user_id")
    @JsonProperty("assigned_user_name")
    private String assignedUserName;

    @Description("Ссылка пользователя, связано с assigned_user_id")
    @JsonProperty("assigned_user_link")
    private String assignedUserLink;

    @Description("Группы безопасности")
    @JsonProperty("SecurityGroups")
    private String securityGroups;

    @Description("Чекбокс Активность")
    @JsonProperty("activity")
    private String activity;

    @Description("Обязательность этапа")
    @JsonProperty("required_stage")
    private String requiredStage;

    @Description("Упорядочивание этапа")
    @JsonProperty("required_position")
    private String requiredPosition;

    @Description("Номер позиции")
    @JsonProperty("position_sort")
    private String positionSort;

    @Description("Тип события")
    @JsonProperty("event_name")
    private String event_name;

    @Description("Цвет этапа")
    @JsonProperty("color")
    private String color;

    @Description("Иконка этапа")
    @JsonProperty("stage_icon")
    private String stage_icon;

    @Description("")
    @JsonProperty("ssc")
    private String ssc;

    @Description("Отображать окно для ввода данных")
    @JsonProperty("show_window_for_data")
    private String showWindowForData;

    @Description("Отображать попап с оффером")
    @JsonProperty("show_window_for_offer")
    private String showWindowForOffer;

    @Description("Отображать окно с заявкой на выход")
    @JsonProperty("show_window_for_new_employ_exit")
    private String showWindowForNewEmployExit;

    @Description("Проверка почты кандидата перед переводом на этап (1 если требуется проверка)")
    @JsonProperty("required_candidate_email")
    private String requiredCandidateEmail;

    @Description("Отображать Custop popup (проверка СБ)")
    @JsonProperty("show_custom_popup")
    private String showCustomPopup;

    @Description("Отображать попап с вводом корпоративной почты сотрудника")
    @JsonProperty("show_corporate_email_popup")
    private String showCorporateEmailPopup;

    @Description("Можно массово переводить на этап (1 если можно)")
    @JsonProperty("available_for_mass_transfer")
    private String availableForMassTransfer;

    @Description("Отображение попапа для отправки анкеты кадров")
    @JsonProperty("show_send_questionnaire_popup")
    private String showSendQuestionnairePopup;

    @Description("Разрешено прикрепить к вакансии")
    @JsonProperty("allow_attach_to_vacancy")
    private String allowAttachToVacancy;

    @Description("Проверки при переводе на этап")
    @JsonProperty("checks_transferring_to_a_stage")
    private String checksTransferringToAStage;

    @Description("")
    @JsonProperty("stage_statuses_ids")
    private List<String> stageStatusesIds;

    @Description("")
    @JsonProperty("stage_statuses_ids_val")
    private String stageStatusesIdsVal;

    @Description("")
    @JsonProperty("stage_statuses_ids_val_dv")
    private String stageStatusesIdsValDv;

    @Description("")
    @JsonProperty("selection_stage_actions")
    private List<StageActions> selectionStageActions;

    @Description("")
    @JsonProperty("hrpac_selection_stage_hrpac_candidates_1")
    private String hrpacSelectionStageHrpacCandidates1;

    @Description("")
    @JsonProperty("stage_templates_hrpac_selection_stage_1")
    private String stageTemplatesHrpacSelectionStage1;

    @Description("")
    @JsonProperty("hrpac_selection_stage_hrpac_new_eployee_exit")
    private String hrpacSelectionStageHrpacNewEmployeeExit;

    @Description("")
    @JsonProperty("hrpac_data_collection_module")
    private String hrpacDataCollectionModule;

    @Description("")
    @JsonProperty("hrpac_selection_stage_statuses")
    private String hrpacSelectionStageStatuses;
}
