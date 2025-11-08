package ru.t1.consulting.talentforce.api.schema.candidate.response;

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
import ru.t1.consulting.talentforce.api.schema.candidate.CandidateAttributesReqModel;
import ru.t1.consulting.talentforce.utils.extentions.jackson.JsonOffsetDateTime;

import java.time.OffsetDateTime;
import java.util.ArrayList;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class CandidateAttributesRespModel extends CandidateAttributesReqModel {

    @Description("Полное имя кандидата")
    @JsonProperty("name")
    private String name;

    @Description("Идентификатор пользователя, вносившего изменения")
    @JsonProperty("modified_user_id")
    private String modifiedUserId;

    @Description("ID рекрутера (\"1\" для Administrator Admin)")
    @JsonProperty("assigned_user_id")
    private String assignedUserId;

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

    @Description("Имя и Фамилия пользователя, вносившего изменения")
    @JsonProperty("modified_by_name")
    private String modifiedByName;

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

    @Description("Имя и Фамилия пользователя, связано с assigned_user_id")
    @JsonProperty("assigned_user_name")
    private String assignedUserName;

    @Description("Ссылка пользователя, связано с assigned_user_id")
    @JsonProperty("assigned_user_link")
    private String assignedUserLink;

    @Description("Группы безопасности")
    @JsonProperty("SecurityGroups")
    private String securityGroups;

    @Description("ID навыков кандидата (будет массив)") //GET {{baseUrl}/Api/V8/module/HRPAC_SKILLS
    @JsonProperty("skills_ids")
    private ArrayList<SkillsTraining> skillsIds;

    @Description("ID тегов кандидата (будет массив)") //GET {{baseUrl}/Api/V8/module/HRPAC_TAGS
    @JsonProperty("tags_ids")
    private ArrayList<String> tagsIds;

    @Description("Идентификатор анкеты кандидата")
    @JsonProperty("questionnaire")
    private String questionnaire;

    @Description("Возраст кандидата")
    @JsonProperty("age")
    private Integer age;

    @Description("Наименование локации из hrpac_cities_id_c")
    @JsonProperty("location_id")
    private String locationId;

    @Description("Город")
    @JsonProperty("city")
    private String city;

    @Description("")
    @JsonProperty("hrpac_selection_stage_id_c")
    private String hrpacSelectionStageIdC;

    @Description("Наименование файла с фотографией в карточке кандидата")
    @JsonProperty("photo")
    private String photo;

    @Description("Последнее место работы (парсинг через плагин)")
    @JsonProperty("last_work")
    private String lastWork;

    @Description("Последняя должность (парсинг через плагин)")
    @JsonProperty("last_post")
    private String lastPost;

    @Description("Верстка полного текста резюме (парсинг через плагин)")
    @JsonProperty("resume_text")
    private String resumeText;

    @Description("Идентификатор распознанного через плагин резюме кандидата")
    @JsonProperty("candidate_resume_text_id")
    private String candidateResumeTextId;

    @Description("Наименование источника резюме кандидата")
    @JsonProperty("resume_source_id")
    private String resumeSourceId;

    @Description("")
    @JsonProperty("talantix_id")
    private String talantixId;

    @Description("")
    @JsonProperty("candidates_number")
    private Integer candidatesNumber;

    @Description("Средства связи кандитата")
    @JsonProperty("communications")
    private ArrayList<Communication> communications;

    @Description("Основная почта кандидата, заполняется исходя из communications")
    @JsonProperty("main_email")
    private String mainEmail;

    @Description("Основной телефон кандидата, заполняется исходя из communications")
    @JsonProperty("main_phone")
    private String mainPhone;

    @Description("")
    @JsonProperty("communications_serch")
    private String communicationsSerch;

    @Description("Места работы кандидата")
    @JsonProperty("candidates_jobs")
    private ArrayList<CandidatesJob> candidatesJobs;

    @Description("")
    @JsonProperty("last_comments")
    private String lastComments;

    @Description("")
    @JsonProperty("salary_min")
    private String salaryMin;

    @Description("")
    @JsonProperty("salary_max")
    private String salaryMax;

    @Description("")
    @JsonProperty("age_min")
    private String ageMin;

    @Description("")
    @JsonProperty("age_max")
    private String ageMax;

    @Description("")
    @JsonProperty("tags_ids_val")
    private String tagsIdsVal;

    @Description("")
    @JsonProperty("salary_group")
    private String salaryGroup;

    @Description("")
    @JsonProperty("skills_ids_val")
    private String skillsIdsVal;

    @Description("")
    @JsonProperty("resume_format")
    private String resumeFormat;

    @Description("")
    @JsonProperty("resume_template")
    private String resumeTemplate;

    @Description("")
    @JsonProperty("corporate_email")
    private String corporateEmail;

    @Description("")
    @JsonProperty("year_of_birth")
    private String yearOfBirth;

    @Description("")
    @JsonProperty("telegram_checked")
    private String telegramChecked;

    @Description("")
    @JsonProperty("login")
    private String login;

    @Description("")
    @JsonProperty("pass")
    private String pass;

    @Description("")
    @JsonProperty("decoded_pass")
    private String decodedPass;

    @Description("")
    @JsonProperty("date_pass_entered")
    private String datePassEntered;

    @Description("Статус отправки кандидату согласия ПдН")
    @JsonProperty("pd_status")
    private String pdStatus;

    @Description("")
    @JsonProperty("vacancy_progress")
    private String vacancyProgress;

    @Description("")
    @JsonProperty("comment_resume")
    private String commentResume;

    @Description("")
    @JsonProperty("vacancy_selected_for_resume")
    private String vacancySelectedForResume;

    @Description("Первая буква фамилии кандидата")
    @JsonProperty("first_letter_of_ln")
    private String firstLetterOfLn;

    @Description("")
    @JsonProperty("detail_experience")
    private ArrayList<DetailExperience> detailExperience;

    @Description("")
    @JsonProperty("education")
    private ArrayList<Education> education;

    @Description("")
    @JsonProperty("language_proficiency")
    private ArrayList<LanguageProficiency> languageProficiency;

    @Description("")
    @JsonProperty("skills_training")
    private ArrayList<SkillsTraining> skillsTraining;
}
