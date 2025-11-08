package ru.t1.consulting.talentforce.testdata.SQL;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.qameta.allure.Step;
import lombok.*;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.*;
import ru.t1.consulting.talentforce.pages.candidatesVerification.BoardVerificationStagesPage.BoardsPages;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager;
import ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.VerificationStage;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

import static com.sun.mail.util.ASCIIUtility.getBytes;
import static java.lang.Integer.parseInt;
import static ru.t1.consulting.talentforce.pages.BasePage.convertDate;
import static ru.t1.consulting.talentforce.pages.BasePage.convertStringToLocalDateTime;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.CandidateManager.MeansOfCommunication.EMAIL;


public class SQL extends DatabaseConnectionManager {


    public SQLCandidates getSQLCandidates() {
        return new SQLCandidates();
    }

    public SQLUsers getSQLUsers() {
        return new SQLUsers();
    }

    public SQLCoordination getSQLCoordination() {
        return new SQLCoordination();
    }

    public SQLVacancies getSQLVacancies() {
        return new SQLVacancies();
    }

    public SQLSelectionStage getSQLSelectionStage() {
        return new SQLSelectionStage();
    }

    public SQLComments getSQLComments() {
        return new SQLComments();
    }

    /**
     * Получить список шаблонов писем с типом для настройки SLA
     */
    public List<String> getListEmailTemplatesWithType(String type) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM email_templates et WHERE deleted=0 AND type=:type ORDER BY date_modified DESC;""")
                    .addParameter("type", type)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить ID шаблона письма, который используется для SLA
     */
    public String getEmailTemplateIdForSla() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT id FROM email_templates et WHERE deleted=0 AND type='email' ORDER BY random() LIMIT 1;""")
                    .executeScalar(String.class);
        }
    }


    /**
     * Получить случайное наименование/id поля этапа, доступного для массовых действий (кроме этапа "Отказ" и "Добавлен")
     */
    public NameId getRandomStageForMassActions(String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT hss.id,hss.name FROM hrpac_selection_stage hss
                            LEFT JOIN stage_templates_hrpac_selection_stage_1 sthss ON (hss.id = sthss.hrpac_selection_stage_id)
                            LEFT JOIN stage_templates_hrpac_vacancy sthv ON (sthss.stage_templates_id = sthv.stage_templates_id)
                            WHERE sthv.hrpac_vacancy_id = :idVacancy
                            AND sthv.deleted=0 AND sthss.deleted=0
                            AND hss.deleted=0 AND hss.available_for_mass_transfer ='1' AND hss.name NOT IN('Отказ','Добавлен');""")
                    .addParameter("idVacancy", idVacancy)
                    .executeAndFetch(NameId.class).get(0);
        }
    }

    /**
     * Получить случайное наименование/id поля этапа, доступного для массовых действий (кроме этапа "Отказ" и "Добавлен")
     */
    public List<String> getListOfDisabledStageForMassActions(String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT hss.name FROM hrpac_selection_stage hss
                            LEFT JOIN stage_templates_hrpac_selection_stage_1 sthss ON (hss.id = sthss.hrpac_selection_stage_id)
                            LEFT JOIN stage_templates_hrpac_vacancy sthv ON (sthss.stage_templates_id = sthv.stage_templates_id)
                            WHERE sthv.hrpac_vacancy_id = :idVacancy
                            and sthv.deleted=0 and sthss.deleted=0
                            and hss.available_for_mass_transfer ='0' and hss.name not in('Отказ','Добавлен');""")
                    .addParameter("idVacancy", idVacancy)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить "ID навыка" по его названию: {name}
     */
    public String getIdSkillsBySkillName(String skillName) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id FROM hrpac_skills hs WHERE name =:skillName;")
                    .addParameter("skillName", skillName)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить наименование случайной роли для пользователя
     */
    public String getNameUserRole() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM acl_roles ar WHERE name!='Новый пользователь'\s
                            and name!='Администратор' and name!='Zabbix' and name!='AT_Recruiter'\s
                            and deleted=0 ORDER BY random() LIMIT 1;
                            """)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить список ролей
     */
    public List<String> getListRoleName() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM acl_roles ar " +
                            "WHERE name!='Новый пользователь' and name!='Администратор' and name!='Zabbix' and deleted=0;")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить ID роли по ее наименованию: {name}
     */
    public String getIDUserRole(final String name) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id FROM acl_roles ar WHERE name=:name and deleted=0;")
                    .addParameter("name", name)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить пользователя по логину: {user_name}
     */
    public UserModel getUserByUserName(final String userName) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT * FROM users WHERE user_name=:userName")
                    .addParameter("userName", userName)
                    .executeAndFetch(UserModel.class).get(0);
        }
    }

    /**
     * Получить список "Источник резюме" по алфавиту
     */
    public List<String> getListResumeSourcesAlphabetically() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name FROM hrpac_sources hs WHERE deleted=0 ORDER BY name ASC;""")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить случайное значение поля "Резюме, Источник"
     */
    public NameId getSourceCandidate() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name FROM hrpac_sources WHERE deleted=0 ORDER BY random() LIMIT 1")
                    .executeAndFetch(NameId.class).get(0);
        }
    }

    /**
     * Получить случайное значение поля "Резюме, Источник"
     */
    public NameId getVacancyDifficultLevel() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name FROM hrpac_vacancy_difficulty_level WHERE deleted=0 ORDER BY random() LIMIT 1")
                    .executeAndFetch(NameId.class).get(0);
        }
    }

    /**
     * Получить количество записей в справочнике "hrpac_sources" по наименованию источника привлечения
     */
    public int getCountSources(String nameSource) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT count(*) FROM hrpac_sources WHERE name =:nameSource;")
                    .addParameter("nameSource", nameSource)
                    .executeScalar(int.class);
        }
    }

    /**
     * Удалить запись в справочнике "hrpac_sources" по наименованию источника привлечения
     */
    public void deleteSources(String nameSource) {
        try (Connection connection = open()) {
            connection.createQuery("update hrpac_sources set deleted = 1 WHERE name =:nameSource;")
                    .addParameter("nameSource", nameSource)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить случайное наименование/id поля "Локация"
     */
    public NameId getRandomCities() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name FROM hrpac_cities WHERE name NOT LIKE '%,%' and name NOT LIKE '%;%' and name NOT LIKE '% %' and id!='bf60dc06-05f0-f2ee-c73d-8227086fd213' and deleted=0 ORDER BY random() LIMIT 1")
                    .executeAndFetch(NameId.class).get(0);
        }
    }

    /**
     * Получить случайное наименование/id поля "Валюта"
     */
    public NameId getRandomCurrency() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name FROM currencies WHERE deleted=0 ORDER BY random() LIMIT 1")
                    .executeAndFetch(NameId.class).get(0);
        }
    }

    /**
     * Получить наименование поля "Валюта" по id
     */
    public String getCurrencyName(String id) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM currencies WHERE id=:id;")
                    .addParameter("id", id)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить наименование поля "Валюта" по id
     */
    public String getCurrencySymbol(String id) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT symbol FROM currencies WHERE id=:id;")
                    .addParameter("id", id)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить наименование поля "Локация" по id
     */
    public String getCities(String idCity) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM hrpac_cities hc WHERE id =:idCity;")
                    .addParameter("idCity", idCity)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить случайное наименование/id поля "Навык"
     */
    public NameId getRandomSkill() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name FROM hrpac_skills WHERE source_name='manual' and deleted=0 ORDER BY random() LIMIT 1")
                    .executeAndFetch(NameId.class).get(0);
        }
    }

    /**
     * Получить случайное наименование/id поля "Тэг"
     */
    public NameId getRandomTag() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name FROM hrpac_tags ht WHERE deleted=0 AND name NOT LIKE '%''%' ORDER BY random() LIMIT 1;")
                    .executeAndFetch(NameId.class).get(0);
        }
    }

    /**
     * Получить id тэга по наименованию
     */
    public String getTagId(String tag) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id FROM hrpac_tags ht WHERE deleted=0 and name = :tag LIMIT 1;")
                    .addParameter("tag", tag)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить количество записей в справочнике "hrpac_tags" по наименованию тега
     */
    public int getCountTag(String nameTag) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT count(*) FROM hrpac_tags WHERE name =:nameTag;")
                    .addParameter("nameTag", nameTag)
                    .executeScalar(int.class);
        }
    }

    /**
     * Удалить запись в справочнике "hrpac_tags" по наименованию тега
     */
    public void deleteTag(String nameTag) {
        try (Connection connection = open()) {
            connection.createQuery("update hrpac_tags set deleted = 1 WHERE name =:nameTag;")
                    .addParameter("nameTag", nameTag)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить список общий тегов по алфавиту
     */
    public List<String> getListCommonTagsAlphabetically() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM hrpac_tags ht WHERE deleted=0 and my_tag=0 ORDER BY name ASC LIMIT 50;")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить случайное наименование/id поля "Бизнес Юнит"
     */
    public NameId getRandomBusinessUnit() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name FROM hrpac_business_units WHERE deleted = '0' ORDER BY random() LIMIT 1")
                    .executeAndFetch(NameId.class).get(0);
        }
    }

    /**
     * Получить случайное наименование/id поля "Проект"
     */
    public NameId getRandomProject() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name FROM project WHERE deleted=0 and name NOT in ('') ORDER BY random() LIMIT 1")
                    .executeAndFetch(NameId.class).get(0);
        }
    }

    /**
     * Получить случайное наименование/id поля "PDF шаблон"
     */
    public NameId getRandomPDFTemplate() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name FROM aos_pdf_templates WHERE deleted=0 and type IN ('HRPAC_CANDIDATES') ORDER BY random() LIMIT 1")
                    .executeAndFetch(NameId.class).get(0);
        }
    }

    /**
     * Выбрать сотрудника из БД для заполнения анкеты
     */
    public UserModel getNameUserTest() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT * FROM users WHERE deleted=0 AND status='Active' and user_name!='secretadmin' and role_user_id is not null ORDER BY random() LIMIT 1")
                    .executeAndFetch(UserModel.class).get(0);
        }
    }

    /**
     * Проверка существования логина пользователя: {login}
     */
    public boolean checkPresenceUserLogin(final String login) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT COUNT(1) FROM users WHERE user_name=:login")
                    .addParameter("login", login)
                    .executeScalar(Integer.class) > 0;
        }
    }

    /**
     * Проверка существования города
     */
    public boolean checkPresenceCity(String city) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT COUNT(1) FROM hrpac_cities hc WHERE name =:city;")
                    .addParameter("city", city)
                    .executeScalar(Integer.class) > 0;
        }
    }

    /**
     * Установить пройденными этапы до выбранного
     */
    public void setPassedStagesBefore(final String idCandidate, final String idVacancy, final String idStage) {
        int sortNumber = getSQLSelectionStage().getSortStageNumber(idCandidate, idVacancy, idStage);
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_selection_stage_candidates_1 SET done=1,date_start_stage=CURRENT_TIMESTAMP,this_stage=0" +
                            " WHERE hrpac_candidates_id=:idCandidate and hrpac_vacancy_id=:idVacancy and deleted=0 and sort<:sortNumber")
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("sortNumber", sortNumber)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Установить непройденными этапы после выбранного
     */
    public void setUnPassedStagesAfter(final String idCandidate, final String idVacancy, final String idStage) {
        Integer sortNumber = getSQLSelectionStage().getSortStageNumber(idCandidate, idVacancy, idStage);
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_selection_stage_candidates_1 SET done=0,date_start_stage=NULL,this_stage=0" +
                            " WHERE hrpac_candidates_id=:idCandidate and hrpac_vacancy_id=:idVacancy and deleted=0 and sort>:sortNumber")
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("sortNumber", sortNumber)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить номер текущего этапа в карточке Кандидата для выбранной вакансии
     */
    public String getCurrentSortStageNumber(final String idCandidate, final String idVacancy) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT sort FROM hrpac_selection_stage_candidates_1 WHERE hrpac_candidates_id=:idCandidate and hrpac_vacancy_id=:idVacancy and deleted=0 and this_stage='1';")
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("idVacancy", idVacancy)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить наименование основного "Шаблона этапа подбора"
     */
    public String getMainStageTemplate() {
        try (Connection connection = open()) {
            String template = connection.createQuery("SELECT name FROM stage_templates st WHERE main_template =1 AND deleted =0 LIMIT 1;")
                    .executeScalar(String.class);
            return template == null ? "" : template;
        }
    }

    /**
     * Получить наименование основного "Шаблона этапа подбора"
     */
    public NameId getNameIdMainTemplate() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name FROM stage_templates st WHERE main_template =1 AND deleted =0 LIMIT 1;")
                    .executeAndFetch(SQL.NameId.class).get(0);
        }
    }

    /**
     * Получить наименование случайного "Шаблона этапа подбора"
     */
    public String getRandomStageTemplate() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT name FROM stage_templates WHERE deleted =0;")
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить случайное значение поля "Уровень сложности вакансии"
     */
    public NameId getRandomVacancyLevelDiff() {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT id, name FROM hrpac_vacancy_difficulty_level hvdl WHERE deleted =0 ORDER BY random() LIMIT 1;")
                    .executeAndFetch(NameId.class).get(0);
        }
    }

    /**
     * Получить наименование "Шаблона этапа подбора" по id: {nameStageTemplate}
     */
    public String getStageTemplateName(final String vacancyId) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name
                            FROM stage_templates s
                            WHERE s.id IN (SELECT sthv.stage_templates_id
                            FROM stage_templates_hrpac_vacancy sthv WHERE sthv.hrpac_vacancy_id=:vacancyId);""")
                    .addParameter("vacancyId", vacancyId)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Установить чекбокс "разрешено прикрепить к вакансии" на этапе подбора
     */
    public void setCheckboxAllowToAttachToVacancy(String stageName, int checkboxValue) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_selection_stage set allow_attach_to_vacancy =:checkboxValue WHERE name =:stageName;")
                    .addParameter("stageName", stageName)
                    .addParameter("checkboxValue", checkboxValue)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Установить логин для ЛЛК
     */
    public CandidateModel setLoginLKK(CandidateModel candidate) {
        String login = getSQLCandidates().getValueCommunication(candidate.getId(), EMAIL);
        return setLoginLKK(candidate, login);
    }

    public CandidateModel setLoginLKK(CandidateModel candidate, String login) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_candidates SET login=:login WHERE id=:idCandidate;")
                    .addParameter("idCandidate", candidate.getId())
                    .addParameter("login", login)
                    .executeUpdate();
            connection.commit();
        }
        candidate.setLogin(login);
        return candidate;
    }

    /**
     * Установить пароль для ЛКК
     */
    public void setPasswordLKK(final String idCandidate, final String password) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_candidates SET pass=encode(:pass::bytea, 'base64') WHERE id=:idCandidate;")
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("pass", password)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить логин для ЛЛК
     */
    public String getLoginLKK(final String idCandidate) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT login FROM hrpac_candidates hc WHERE id=:idCandidate")
                    .addParameter("idCandidate", idCandidate)
                    .executeScalarList(String.class).get(0);
        }
    }

    /**
     * Получить пароль для ЛЛК
     */
    public String getPasswordLKK(final String idCandidate) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT convert_from(decode(pass, 'base64'), 'UTF8') ::CHAR(30) FROM hrpac_candidates hc WHERE id=:idCandidate")
                    .addParameter("idCandidate", idCandidate)
                    .executeScalar(String.class);
        }
    }

    /**
     * Установить значение "Проверять наличие e-mail у кандидата" для этапа Служба безопасности
     */
    public void setRequiredCandidateEmailForStage(CandidateManager.SelectionStage stage) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_selection_stage SET required_candidate_email=1 WHERE name=:name")
                    .addParameter("name", stage.getName())
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить "Имя отправителя"(smtp_from_name) для исходящей почты пользователя
     */
    public String getSendersNameOutboundEmail(final String nameUSer) {
        String idUser = getSQLUsers().getIdUser(nameUSer);
        try (Connection connection = open()) {
            return connection.createQuery("SELECT smtp_from_name FROM outbound_email WHERE user_id=:idUser")
                    .addParameter("idUser", idUser)
                    .executeScalarList(String.class)
                    .get(0);
        }
    }

    /**
     * Получить "Адрес отправителя"(smtp_from_addr) для исходящей почты пользователя
     */
    public String getSendersAddressOutboundEmail(final String nameUSer) {
        String idUser = getSQLUsers().getIdUser(nameUSer);
        try (Connection connection = open()) {
            return connection.createQuery("SELECT smtp_from_name FROM outbound_email WHERE user_id=:idUser")
                    .addParameter("idUser", idUser)
                    .executeScalarList(String.class)
                    .get(0);
        }
    }

    /**
     * Перемещение этапа подбора в конец списка используемых этапов в шаблоне
     */
    public void moveTopStagePosition(final String stagesTemplateId, final String nameStage) {
        String idStage = getSQLSelectionStage().getStageIdByName(nameStage);
        try (Connection connection = beginTransaction()) {
            //получить sort первого этапа из списка используемых этапов (редактируемых)
            String targetPos = connection.createQuery(""" 
                            SELECT sort FROM stage_templates_hrpac_selection_stage_1
                            WHERE stage_templates_id=:idTemplate and deleted=0
                            and hrpac_selection_stage_id in (select id FROM hrpac_selection_stage hss
                            WHERE required_stage ='not_required') order by sort ASC;""")
                    .addParameter("idTemplate", stagesTemplateId)
                    .executeScalarList(String.class).get(0);
            int currentPos = getNumberPositionStage(stagesTemplateId, nameStage);
            connection.createQuery("UPDATE stage_templates_hrpac_selection_stage_1 set sort=sort-1 " +
                            "WHERE stage_templates_id=:idTemplate and deleted=0 and sort<:currentPos and sort>=:targetPos")
                    .addParameter("currentPos", currentPos)
                    .addParameter("targetPos", targetPos)
                    .addParameter("idTemplate", stagesTemplateId)
                    .executeUpdate();
            connection.createQuery("UPDATE stage_templates_hrpac_selection_stage_1 set sort=:targetPos " +
                            "WHERE stage_templates_id=:idTemplate and deleted=0 and hrpac_selection_stage_id=:idStage")
                    .addParameter("idStage", idStage)
                    .addParameter("targetPos", targetPos)
                    .addParameter("idTemplate", stagesTemplateId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удаление этапа подбора
     */
    public void deleteStage(String nameStage) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update hrpac_selection_stage set deleted=1 WHERE name = :nameStage;")
                    .addParameter("nameStage", nameStage)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить номер позиции этапа в списке этапов подбора шаблона
     */
    public int getNumberPositionStage(String stagesTemplateId, String nameStage) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT sort FROM stage_templates_hrpac_selection_stage_1
                            WHERE stage_templates_id = :stagesTemplateId
                            and deleted=0 and  hrpac_selection_stage_id in (SELECT id FROM hrpac_selection_stage WHERE name = :nameStage);""")
                    .addParameter("stagesTemplateId", stagesTemplateId)
                    .addParameter("nameStage", nameStage)
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить ID анкеты ЛКК
     */
    public String getIdCandidateQuestionnaire(String idCandidate, BoardsPages typeQuestionnaire) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT id FROM lkk_candidate_questionnaire lcq WHERE candidate_id=:idCandidate and type_items=:type""")
                    .addParameter("idCandidate", idCandidate)
                    .addParameter("type", typeQuestionnaire.getValue())
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить анкету по её ID
     */
    public QuestionnaireModel getCandidateQuestionnaire(String idQuestionnaire, BoardsPages typeQuestionnaire) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT * FROM lkk_candidate_questionnaire lcq WHERE id=:idQuestionnaire and type_items=:type""")
                    .addParameter("idQuestionnaire", idQuestionnaire)
                    .addParameter("type", typeQuestionnaire.getValue())
                    .executeAndFetchFirst(QuestionnaireModel.class);
        }
    }

    /**
     * Получить список пользователей, добавленных в группу {groupName}
     */
    public List<String> getListOfGroupMembers(String groupName) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT user_id FROM securitygroups_users su WHERE securitygroup_id in
                             (SELECT id FROM securitygroups s WHERE name = :groupName);""")
                    .addParameter("groupName", groupName)
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить дату создания анкеты кандидата
     */
    public String getDateCreateFromLKKQuestionnaire(String idCandidate) {
        String date;
        try (Connection connection = open()) {
            date = connection.createQuery("""
                            SELECT date_entered FROM lkk_candidate_questionnaire WHERE candidate_id=:idCandidate;""")
                    .addParameter("idCandidate", idCandidate)
                    .executeScalar(String.class);
        }
        return convertStringToLocalDateTime(date, "yyyy-MM-dd HH:mm:ss.SSSSSS", "dd.MM.yyyy");
    }

    /**
     * Создание pdf-шаблона резюме
     */
    public void createResumePdfTemplate(String nameTemplate) {
        String description = "<div class=\"body\" style=\"margin: 0 auto; font-family: ALS Hauss;\"><div class=\"content\" style=\"padding: 10px 10px 0px 10px; margin: 0px 10px 0px 10px;\"><div class=\"content__title\"><p class=\"text grey\" style=\"padding-left: 240px;\" dir=\"ltr\"><strong style=\"color: #0071bc; font-size: xx-large;\">$hrpac_candidates_name</strong></p><p class=\"text grey\" style=\"padding-left: 240px;\" dir=\"ltr\"><span style=\"font-size: 30px;\"><strong>$hrpac_candidates_photo_sodn</strong></span></p><p class=\"text grey\" style=\"padding-left: 240px;\" dir=\"ltr\"><span style=\"font-size: 30px;\"><strong>$hrpac_candidates_photo$hrpac_candidates_photo_eodn</strong></span></p><p class=\"text grey\"><span><strong><span style=\"font-size: medium;\">Дата рождения: </span></strong></span><span style=\"color: #000000; font-size: medium;\">$hrpac_candidates_birth_date</span></p><p class=\"text grey\"><strong><span>Возраст: </span></strong>$hrpac_candidates_age</p><p class=\"text grey\"><span style=\"font-size: medium;\"><strong><span>Средства связи:</span><br /></strong><span style=\"color: #000000;\">$hrpac_candidates_means_of_communication_link^value_type,value^</span></span></p><p class=\"text grey\"><span style=\"font-size: medium;\"><strong>Комментарии:</strong></span><span style=\"color: #000000; font-size: medium;\">$hrpac_candidates_comment_resume</span></p><hr /><p class=\"text grey\"> </p><p class=\"text grey\"><strong><strong>Желаемая должность</strong></strong></p><p class=\"text grey\"><span>$hrpac_candidates_specialty</span></p><p class=\"text grey\"><span style=\"color: #0000ff; font-size: medium;\"><strong><span style=\"color: #000000;\">Опыт работы:</span><br /></strong><span style=\"color: #000000;\">$hrpac_candidates_experience_rs^^</span></span></p><p class=\"text grey\"><strong>Образование</strong></p><p class=\"text grey\">$hrpac_candidates_education_rs^university,specialization,education_lvl,year_of_graduation^</p><p class=\"text grey\"><span style=\"font-size: medium;\"><strong>Навыки: </strong></span><span style=\"color: #000000; font-size: medium;\">$hrpac_candidates_resume_name_skills_ids</span></p><p class=\"text grey\"><span><strong>О себе: </strong></span>$hrpac_candidates_about_oneself</p><p class=\"text grey\"> </p></div></div></div>";
        String pdfHeader = "<div class=\"header\" style=\"width: 100%; height: 190px; background-image: url('https://static.talentforce.ru/public/OfferPic.png'); background-position: center; background-size: cover;\"> </div>";
        String pdfFooter = """
                <div class="footer" style="display: flex; flex-direction: row-reverse; justify-content: space-between; width: 100%;">
                <div class="footer__image"><img style="width: 584px; background-size: cover; margin-left: 315px; margin-bottom: -40px;" src="https://static.talentforce.ru/public/offerpattern.png" alt="" height="153" /></div>
                </div>""";
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO aos_pdf_templates (id, name, date_entered, date_modified, modified_user_id, created_by,
                            description,deleted,assigned_user_id,active,type, pdfheader, pdffooter,margin_left, margin_right, margin_top,margin_bottom,margin_header,margin_footer,
                            page_size, orientation, only_text)
                            values (:id, :nameTemplate, :date_entered, :date_modified, '1', '1',
                            :description, 0, '1', 1,'HRPAC_CANDIDATES', :pdfheader, :pdffooter, 10,10,60,45,5,25,'A4','Portrait',0)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("nameTemplate", nameTemplate)
                    .addParameter("date_entered", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("description", description)
                    .addParameter("pdfheader", pdfHeader)
                    .addParameter("pdffooter", pdfFooter)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Создание pdf-шаблона оффера
     */
    public void createOfferPdfTemplate(String nameTemplate, String description) {
        String pdfHeader = "<div class=\"header\" style=\"width: 1000px; height: 210px; background-image: url('https://static.talentforce.ru/public/OfferPic.png'); background-position: center; background-size: cover;\">\n" +
                "</div>";
        String pdfFooter = "<p><img style=\"wigth: 100%;\" src=\"https://static.talentforce.ru/public/offerpattern.png\" alt=\"\" /></p>";
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO aos_pdf_templates (id, name, date_entered, date_modified, modified_user_id, created_by,
                            description,deleted,assigned_user_id,active,type, pdfheader, pdffooter,margin_left, margin_right, margin_top,margin_bottom,margin_header,margin_footer,
                            page_size, orientation, only_text)
                            values (:id, :nameTemplate, :date_entered, :date_modified, '1', '1',
                            :description, 0, '1', 1,'HRPAC_OFFERS', :pdfheader, :pdffooter, 0,0,60,60,0,-3,'A4','Portrait',0);""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("nameTemplate", nameTemplate)
                    .addParameter("date_entered", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("description", description)
                    .addParameter("pdfheader", pdfHeader)
                    .addParameter("pdffooter", pdfFooter)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Создать pdf-шаблон карьерной страницы
     */
    @Step("Создание PDF-шаблона с наименованием {nameTemplate}")
    public void createPdfTemplate(String nameTemplate, String userId, String description) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO aos_pdf_templates (id, name, date_entered, date_modified, modified_user_id, created_by,
                            description,deleted,assigned_user_id,active,type,margin_left, margin_right, margin_top,margin_bottom,margin_header,margin_footer,
                            page_size, orientation, only_text)
                            values (:id, :nameTemplate, :date_entered, :date_modified, :userId, :userId,
                            :description, 0, :userId, 1,'HRPAC_VACANCY',15,15,16,16,9,9,'A4','Portrait',1)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("nameTemplate", nameTemplate)
                    .addParameter("date_entered", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("userId", userId)
                    .addParameter("description", description)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить id pdf-шаблон по его наименованию
     */
    public String getPdfTemplateIdByName(String templateName) {
        try (Connection connection = beginTransaction()) {
            return connection.createQuery("SELECT * FROM aos_pdf_templates apt WHERE name =:templateName;")
                    .addParameter("templateName", templateName)
                    .executeScalar(String.class);
        }
    }

    /**
     * Удалить pdf-шаблон c наименованием {templateName}
     */
    public void deletePdfTemplate(String templateName) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update aos_pdf_templates set deleted=1 WHERE name=:templateName;")
                    .addParameter("templateName", templateName)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Создать email шаблон
     */
    @Step("Создание email шаблона с наименованием {nameTemplate}")
    public void createEmailTemplate(String nameTemplate, String subject) {
        String description = "Письмо сотрудникам СБ и администраторам с pdf анкетой из ЛКК";
        String body = """
                Привет!
                
                $hrpac_candidates_name заполнил(а) анкету СБ.
                
                Содержание анкеты и прикрепленные документы можно найти по [ссылке](https://stagehr.tsconsulting.com/index.php?module=LKK_CANDIDATE_QUESTIONNAIRE&offset=1&stamp=1627290576016094800&return_module=LKK_CANDIDATE_QUESTIONNAIRE&action=DetailView&record=$lkk_candidate_questionnaire_id)
                
                $lkk_candidate_questionnaire_verification_stage
                $lkk_candidate_questionnaire_layout_form
                
                $lkk_candidate_questionnaire_ticket_type
                
                С уважением,
                
                Автоматическая рассылка команды TalentForce""";
        String body_html = "<div class=\"mozaik-inner\" style=\"max-width:600px;font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:rgb(68,68,68);padding:0px 30px;margin:0px auto;width:600px;background-color:rgb(250,250,250);\"><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\">Привет!</p><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\"><br style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px auto;\" /></p><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\">$hrpac_candidates_name заполнил(а) анкету СБ.</p><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\">Содержание анкеты и прикрепленные документы можно найти по <a style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px auto;\" href=\"https://stagehr.tsconsulting.com/index.php?module=LKK_CANDIDATE_QUESTIONNAIRE&offset=1&stamp=1627290576016094800&return_module=LKK_CANDIDATE_QUESTIONNAIRE&action=DetailView&record=$lkk_candidate_questionnaire_id\">ссылке</a>  <br style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px auto;\" /></p><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\">$lkk_candidate_questionnaire_verification_stage<br style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px auto;\" />$lkk_candidate_questionnaire_layout_form</p><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\">$lkk_candidate_questionnaire_ticket_type</p><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\">$hrpac_candidates_gender</p><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\"><br style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:rgb(68,68,68);padding:0px;margin:0px auto;\" /></p><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\"><br style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px auto;\" /></p><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\"><br style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px auto;\" /></p><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\"><br style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px auto;\" /></p><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\"><br style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px auto;\" /></p><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\"><span style=\"color:#444444;font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;padding:0px;margin:0px auto;\"><span style=\"font-size:14px;font-family:Arial, Helvetica, sans-serif;line-height:22.4px;color:#444444;padding:0px;margin:0px auto;\">С уважением, </span></span></p><p style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:#444444;padding:0px;margin:0px;\"><span style=\"color:#444444;font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;padding:0px;margin:0px auto;\"><span style=\"font-size:14px;font-family:Arial, Helvetica, sans-serif;line-height:22.4px;color:#444444;padding:0px;margin:0px auto;\">Автоматическая рассылка команды TalentForce</span></span></p><div class=\"mozaik-clear\" style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:rgb(68,68,68);padding:0px;margin:0px;height:0px;\"><br style=\"font-family:Arial, Helvetica, sans-serif;font-size:14px;line-height:22.4px;color:rgb(68,68,68);padding:0px;margin:0px auto;\" /></div></div>";
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO email_templates (id, date_entered, date_modified, modified_user_id, created_by,
                            published, name, description, subject, body, body_html, deleted, assigned_user_id, text_only,
                            type, add_last_entry, html_only)
                            values (:id, :date, :date, '1', '1', 'off', :name, :description, :subject, :body,
                            :body_html, 0, '1', 0, 'email', 1, 0)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("name", nameTemplate)
                    .addParameter("date", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("description", description)
                    .addParameter("subject", subject)
                    .addParameter("body", body)
                    .addParameter("body_html", body_html)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Создать email шаблона
     */
    @Step("Создание email шаблона с наименованием {nameTemplate}")
    public String createEmailTemplate(String nameTemplate, String subject, String body, String type) {
        String templateId = gtd.generateRowId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO email_templates (id, date_entered, date_modified, modified_user_id, created_by,
                            published, name, description, subject, body, body_html, deleted, assigned_user_id, text_only,
                            type, add_last_entry, html_only)
                            values (:id, :date, :date, '1', '1', 'off', :name, :description, :subject, :body,
                            :body, 0, '1', 0, :type, 1, 0);""")
                    .addParameter("id", templateId)
                    .addParameter("name", nameTemplate)
                    .addParameter("date", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("description", nameTemplate)
                    .addParameter("subject", subject)
                    .addParameter("body", body)
                    .addParameter("type", type)
                    .executeUpdate();
            connection.commit();
        }
        System.out.println("ID сгенерированного шаблона письма: " + templateId);
        return templateId;
    }

    /**
     * Удалить pdf-шаблон c наименованием {templateName}
     */
    public void deleteEmailTemplate(String templateName) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update email_templates set deleted=1 WHERE name=:templateName;")
                    .addParameter("templateName", templateName)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удалить pdf-шаблон уведомления c наименованием {templateName}
     */
    public void deleteNotificationTemplate(String templateName) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update hrpac_notifications_templates set deleted=1 WHERE name=:templateName;")
                    .addParameter("templateName", templateName)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить id шаблона по наименованию {templateName}
     */
    public String getEmailTemplateId(String templateName) {
        try (Connection connection = beginTransaction()) {
            return connection.createQuery("SELECT ID FROM email_templates WHERE name=:templateName;")
                    .addParameter("templateName", templateName)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить отклик по имени кандидата: {idVacancy}
     */
    public ResponseModel getResponseByLastName(String candidateLastName) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT * FROM hrpac_candidate_responds hcr WHERE last_name =:candidateLastName;")
                    .addParameter("candidateLastName", candidateLastName)
                    .executeAndFetchFirst(ResponseModel.class);
        }
    }
    /**
     * Получить отклик по его ID
     */
    public ResponseModel getRespondById(String respondId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT * FROM hrpac_candidate_responds hcr WHERE id =:id;")
                    .addParameter("id", respondId)
                    .executeAndFetchFirst(ResponseModel.class);
        }
    }

    /**
     * Получить значение deleted для документа по id отклика
     */
    public Boolean getDeletedOfResponseDocument(String responseId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT deleted  FROM hrpac_candidate_responds_documents_1 WHERE responds_id = :responseId;")
                    .addParameter("responseId", responseId)
                    .executeScalar(Boolean.class);
        }
    }

    /**
     * Получить значение deleted для документа по id отклика
     */
    public void deleteRespond(String respondId) {
        try (Connection connection = open()) {
            connection.createQuery("update hrpac_candidate_responds_documents_1 set deleted = 1 WHERE id = :respondId;")
                    .addParameter("respondId", respondId)
                    .executeUpdate()
                    .commit();
        }
    }

    /**
     * Добавить в модуле "IR Вопросы" (Категория вопроса "Оценка навыков") вопросы с ключевыми навыками
     */
    public void addIRQuestion(QuestionType questionType, String skill, String idUser) {
        String question = questionType.typeQuestion;
        String idQuestion = UUID.randomUUID().toString();
        String idSkill = sql.getIdSkillsBySkillName(skill);
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO ir_questions (id,name,date_entered,date_modified,modified_user_id,created_by,deleted,question_type,answer_type,sort_in_type,skill_id)
                            values (:id,:name,:date_entered,:date_modified,:modified_user_id,:created_by,:deleted,:question_type,:answer_type,:sort_in_type,:skill_id)""")
                    .addParameter("id", idQuestion)
                    .addParameter("name", skill + "-" + question)
                    .addParameter("date_entered", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("modified_user_id", idUser)
                    .addParameter("created_by", idUser)
                    .addParameter("deleted", 0)
                    .addParameter("question_type", "skills_assessment")
                    .addParameter("answer_type", question)
                    .addParameter("sort_in_type", 1)
                    .addParameter("skill_id", idSkill)
                    .executeUpdate();
            connection.commit();
            if (questionType.answerOption) {
                addIRAnswer(idUser, idQuestion, "Да - " + skill, 0);
                addIRAnswer(idUser, idQuestion, "Нет - " + skill, 1);
            }
        }
    }

    /**
     * Добавить в модуле "IR Ответы" варианты ответов на вопрос
     */
    public void addIRAnswer(String idUser, String idQuestion, String nameAnswer, int sort) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO ir_answer_options (id,name,date_entered,date_modified,modified_user_id,created_by,deleted,ir_question_id,sort)
                            values (:id,:name,:date_entered,:date_modified,:modified_user_id,:created_by,:deleted,:ir_question_id,:sort)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("name", nameAnswer)
                    .addParameter("date_entered", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("modified_user_id", idUser)
                    .addParameter("created_by", idUser)
                    .addParameter("deleted", 0)
                    .addParameter("ir_question_id", idQuestion)
                    .addParameter("sort", sort)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удалить в модуле "IR Вопросы" (Категория вопроса "Оценка навыков") вопросы с ключевыми навыками
     */
    public void deleteIRQuestion(String skill) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update ir_questions set deleted=1 WHERE question_type ='skills_assessment' " +
                            "and skill_id in (SELECT id FROM hrpac_skills hs WHERE name =:skill);")
                    .addParameter("skill", skill)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удалить в модуле "IR Вопросы" (Категория вопроса "Оценка навыков") вопросы с ID
     */
    public void deleteIRQuestionById(String id) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update ir_questions set deleted=1 WHERE id =:id;")
                    .addParameter("id", id)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Создание автозаполненных ответов для анкеты кандидата (фио, дата рождения)
     */
    public List<String> createLkkAnswers(CandidateModel candidate) {
        List<String> id = Arrays.asList(UUID.randomUUID().toString(), UUID.randomUUID().toString(), UUID.randomUUID().toString(), UUID.randomUUID().toString());
        try (Connection connection = beginTransaction()) {
            int i;
            String birthDate = convertDate(String.valueOf(candidate.getBirth_date()), "yyyy-MM-dd", "dd.MM.yyyy");
            String[] param = {candidate.getLast_name(), candidate.getFirst_name(), candidate.getMiddle_name(), birthDate};
            for (i = 0; i < 3; i++) {
                connection.createQuery("""
                                INSERT INTO lkk_answer (id,date_entered,date_modified,modified_user_id,created_by,deleted,line_answer,sub_group_num)
                                VALUES(:id,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,'1','1',0,:param,0);""")
                        .addParameter("param", param[i])
                        .addParameter("id", id.get(i))
                        // .addParameter("typeAnswer",i<3?"line_answer":"date_answer")
                        .executeUpdate();
            }
            connection.createQuery("""
                            INSERT INTO lkk_answer (id,date_entered,date_modified,modified_user_id,created_by,deleted,line_answer,sub_group_num)
                            VALUES(:id,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,'1','1',0,:param,0);""")
                    .addParameter("param", param[3])
                    .addParameter("id", id.get(3))
                    .executeUpdate();
            connection.commit();
        }
        return id;
    }

    /**
     * Получить список анкет на этапе
     */
    public List<String> getListIdQuestionnaire(VerificationStage stage, BoardsPages typeItem) {
        String typeStage = switch (typeItem) {
            case SECURITY -> "verification_stage";
            case HR -> "status_hr";
        };
        try (Connection connection = open()) {
            return connection.createQuery(
                            String.format("SELECT id FROM lkk_candidate_questionnaire lcq WHERE deleted=0 and " +
                                    "type_items='%s' and %s='%s' ORDER BY date_modified_status ASC;", typeItem.getValue(), typeStage, stage.getValue()))
                    .executeScalarList(String.class);
        }
    }

    /**
     * Установить все дни недели как рабочие
     */
    public void setAllDaysAsWorking() {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE aobh_businesshours SET open_status=1 WHERE open_status=0;")
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавить запись в модуль "Последние действия
     */
    public void addTracker(String idUser, Module module, String idItem, String summaryItem, LocalDateTime dateModified) {
        String id;
        try (Connection connection = open()) {
            id = connection.createQuery("""
                            SELECT MAX(id) + 1 FROM tracker WHERE deleted = 0;""")
                    .executeScalar(String.class);
        }
        id = id == null ? "1" : id;
        String idMonitor = UUID.randomUUID().toString();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO tracker (id,monitor_id,user_id,module_name,item_id,item_summary,date_modified,action,session_id,visible,deleted)
                            values (:id,:monitor_id,:user_id,:module_name,:item_id,:item_summary,:date_modified,:action,:session_id,:visible,:deleted)""")
                    .addParameter("id", parseInt(id))
                    .addParameter("monitor_id", idMonitor)
                    .addParameter("user_id", idUser)
                    .addParameter("module_name", module.module)
                    .addParameter("item_id", idItem)
                    .addParameter("item_summary", summaryItem)
                    .addParameter("date_modified", Timestamp.valueOf(dateModified))
                    .addParameter("action", module.action)
                    .addParameter("session_id", "ivs7ticeqk3pei0b3dqu1qv03s")
                    .addParameter("visible", 1)
                    .addParameter("deleted", 0)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить дату последнего действия в модуле
     */
    public LocalDateTime getDateLastAction(String nameReport, String userId) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT date_modified FROM tracker WHERE item_summary=:name and deleted=0 " +
                            "and user_id = :userId;")
                    .addParameter("name", nameReport)
                    .addParameter("userId", userId)
                    .executeScalarList(Timestamp.class).get(0).toLocalDateTime();
        }
    }

    /**
     * Получить одну выбранную запись отчета
     */
    public ReportModel getCustomReport(int rowNumber) {
        try (Connection connection = open()) {
            return connection.createQuery("SELECT * FROM aor_reports WHERE deleted = 0 and action_cstm is not null ORDER BY date_modified ASC, id DESC LIMIT :rowNumber offset 1;")
                    .addParameter("rowNumber", rowNumber)
                    .executeAndFetchFirst(ReportModel.class);
        }
    }

    /**
     * Получить дату обновления записи в таблице "Последние действия"
     */
    public LocalDateTime getDateModifiedTracker(String itemSummary, String userId) {
        String dateFromDB;
        try (Connection connection = open()) {
            dateFromDB = connection.createQuery("SELECT date_modified FROM tracker WHERE item_summary=:item and user_id=:userId;")
                    .addParameter("item", itemSummary)
                    .addParameter("userId", userId)
                    .executeScalar(String.class);
        }
        return LocalDateTime.parse(dateFromDB, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSS"));
    }

    /**
     * Получить список SLA записей для виджета (только просроченные и последний день)
     */
    public List<String> getSlaRecords() {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT can.name
                            FROM hrpac_candidates AS can
                            LEFT JOIN hrpac_selection_stage_candidates_1 AS ssc ON ssc.hrpac_candidates_id = can.id
                            LEFT JOIN hrpac_vacancy AS vac ON ssc.hrpac_vacancy_id = vac.id
                            LEFT JOIN hrpac_selection_stage AS hss ON hss.id = ssc.hrpac_selection_stage_id
                            WHERE can.deleted = 0
                                AND vac.deleted = 0
                                AND ssc.deleted = 0
                                AND hss.deleted = 0
                                AND ssc.this_stage = 1
                                AND (
                                    (ssc.sla_time_left > 0 AND ssc.sla_time_left <= 86400 AND ssc.sla_expired = 0)
                                    OR (ssc.sla_time_left = 0 AND ssc.sla_expired = 1)
                                    OR (ssc.sla_date_end <= NOW() AND ssc.sla_expired = 0 AND ssc.sla_date_end IS NOT NULL)
                                )
                            order by
                                (ssc.sla_time_spent - ssc.sla_time) desc,
                               	can.name desc ;""")
                    .executeScalarList(String.class);
        }
    }

    /**
     * Получить список SLA записей для виджета для пользователя (только просроченные и последний день)
     */
    public List<String> getSlaRecordsWithResponsible(UserModel responsible) {
        try (Connection connection = open()) {
            return connection.createQuery("""
                            SELECT name
                            FROM (
                                SELECT can.name
                                FROM hrpac_candidates AS can
                                LEFT JOIN hrpac_selection_stage_candidates_1 AS ssc ON ssc.hrpac_candidates_id = can.id
                                LEFT JOIN hrpac_vacancy AS vac ON ssc.hrpac_vacancy_id = vac.id
                                LEFT JOIN hrpac_selection_stage AS hss ON hss.id = ssc.hrpac_selection_stage_id
                                LEFT JOIN sla_responsible_for_candidate AS srfc ON srfc.selection_stage_candidates_id = ssc.id
                                WHERE can.deleted = 0
                                    AND vac.deleted = 0
                                    AND ssc.deleted = 0
                                    AND hss.deleted = 0
                                    AND ssc.this_stage = 1
                                    AND srfc.sla_responsible_user_id = :responsibleId
                                    AND (
                                        (ssc.sla_time_left > 0 AND ssc.sla_time_left <= 86400 AND ssc.sla_expired = 0)
                                        OR (ssc.sla_time_left = 0 AND ssc.sla_expired = 1)
                                        OR (ssc.sla_date_end <= NOW() AND ssc.sla_expired = 0 AND ssc.sla_date_end IS NOT NULL)
                                    )
                            ) AS cte
                            GROUP BY cte.name;""")
                    .addParameter("responsibleId", responsible.getId())
                    .executeScalarList(String.class);
        }
    }

    /**
     * Создать шаблон фильтра
     */
    public void createFilterTemplate(String name, HrpacModule module, String idUser) {
        String idTemplate = gtd.generateRowId();
        //todo rework hardcode
        String content = switch (module) {
            case HRPAC_CANDIDATES -> """
                    YTo2OntzOjEzOiJuYW1lX2FkdmFuY2VkIjtzOjE6IjEiO3M6MzQ6ImRhdGVfZW50ZXJlZF9hZHZhbmNlZF9yYW5nZV9jaG9p
                    Y2UiO3M6MToiPSI7czoxMzoic2VhcmNoRm9ybVRhYiI7czoxNToiYWR2YW5jZWRfc2VhcmNoIjtzOjEzOiJzZWFyY2hfbW9k
                    dWxlIjtzOjE2OiJIUlBBQ19DQU5ESURBVEVTIjtzOjE5OiJzYXZlZF9zZWFyY2hfYWN0aW9uIjtzOjQ6InNhdmUiO3M6ODoi
                    YWR2YW5jZWQiO2I6MTt9""";
            case HRPAC_VACANCY -> """
                    YTo5OntzOjMzOiJocnBhY192YWNhbmN5X25hbWVzX2lkX2NfYWR2YW5jZWQiO2E6MTp7aTowO3M6MzY6ImQ4NzNlNWYwLTEx
                    NzctYTJlOC03ZTdmLTYxNjdlNWVmZGFjZSI7fXM6MTk6InNhbGFyeV9taW5fYWR2YW5jZWQiO3M6MDoiIjtzOjE5OiJzYWxh
                    cnlfbWF4X2FkdmFuY2VkIjtzOjA6IiI7czo0MjoiZGF0ZV9zdGF0dXNfbW9kaWZpZWRfYWR2YW5jZWRfcmFuZ2VfY2hvaWNl
                    IjtzOjE6Ij0iO3M6MzI6ImhycGFjX3ZhY2FuY3lfdXNlcl9uYW1lX2FkdmFuY2VkIjtzOjU3OiLQn9C+0LvRjNC30L7QstCw
                    0YLQtdC70YzRgdC60L7QtSDQvdCw0LjQvNC10L3QvtCy0LDQvdC40LUiO3M6MTM6InNlYXJjaEZvcm1UYWIiO3M6MTU6ImFk
                    dmFuY2VkX3NlYXJjaCI7czoxMzoic2VhcmNoX21vZHVsZSI7czoxMzoiSFJQQUNfVkFDQU5DWSI7czoxOToic2F2ZWRfc2Vh
                    cmNoX2FjdGlvbiI7czo0OiJzYXZlIjtzOjg6ImFkdmFuY2VkIjtiOjE7fQ==""";
        };
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO saved_search
                            (id,name,search_module,deleted,date_entered,date_modified,assigned_user_id,contents)
                            VALUES (:idTemplate,:name,:module,0,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,:idUser,:content);""")
                    .addParameter("idTemplate", idTemplate)
                    .addParameter("name", name)
                    .addParameter("module", module.name)
                    .addParameter("idUser", idUser)
                    .addParameter("content", content)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Создать шаблон фильтра с параметрами
     */
    public void createFilterTemplateWithParam(String name, HrpacModule module, LocalDateTime dateModified, String idUser, SavedSearch content) {
        String idTemplate = gtd.generateRowId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO saved_search
                            (id,name,search_module,deleted,date_entered,date_modified,assigned_user_id,contents)
                            VALUES (:idTemplate,:name,:module,0,CURRENT_TIMESTAMP,:date_modified,:idUser,:content);""")
                    .addParameter("idTemplate", idTemplate)
                    .addParameter("name", name)
                    .addParameter("module", module.name)
                    .addParameter("date_modified", Timestamp.valueOf(dateModified))
                    .addParameter("idUser", idUser)
                    .addParameter("content", content.filterContents)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Создать шаблон фильтра с параметрами
     */
    public void createFilterTemplateByTag(String name, HrpacModule module, LocalDateTime dateModified, String idUser, String tagId) {
        String paramKode = "a:6:{s:17:\"tags_ids_advanced\";a:1:{i:0;s:36:\"" + tagId + "\";}" +
                "s:13:\"searchFormTab\";s:15:\"advanced_search\";s:11:\"displayMode\";s:3:\"spa\";s:13:\"search_module\";" +
                "s:16:\"HRPAC_CANDIDATES\";s:19:\"saved_search_action\";s:4:\"save\";s:8:\"advanced\";b:1;}";
        String content = Base64.getEncoder().encodeToString(getBytes(paramKode));
        String idTemplate = gtd.generateRowId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO saved_search
                            (id,name,search_module,deleted,date_entered,date_modified,assigned_user_id,contents)
                            VALUES (:idTemplate,:name,:module,0,CURRENT_TIMESTAMP,:date_modified,:idUser,:content)""")
                    .addParameter("idTemplate", idTemplate)
                    .addParameter("name", name)
                    .addParameter("module", module.name)
                    .addParameter("date_modified", Timestamp.valueOf(dateModified))
                    .addParameter("idUser", idUser)
                    .addParameter("content", content)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить ID категории уведомления (создать при отсутствии в справочнике)
     */
    public String getNotificationCategoryID(String name) {
        String idCategory;
        try (Connection connection = open()) {
            idCategory = connection.createQuery("SELECT id from hrpac_notifications_categories WHERE name = :name;")
                    .addParameter("name", name)
                    .executeScalar(String.class);
        }
        if (idCategory == null) {
            idCategory = gtd.generateRowId();
            try (Connection connection = beginTransaction()) {
                connection.createQuery("""
                                INSERT INTO hrpac_notifications_categories
                                (id, name, date_entered, date_modified, modified_user_id, created_by, deleted,
                                assigned_user_id)
                                VALUES (:idCategory,:name,:date,:date,'1','1',0,'1');""")
                        .addParameter("idCategory", idCategory)
                        .addParameter("name", name)
                        .addParameter("date", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                        .executeUpdate();
                connection.commit();
            }
        }
        return idCategory;
    }

    /**
     * Создать шаблон уведомления
     */
    @Step("Создание email шаблона с наименованием {nameTemplate}")
    public String createNotificationTemplate(String nameTemplate, String bodyFileName, String key) {
        String body = null;
        try {
            body = Files.readString(Paths.get("src/test/resources/file/notificationTemplates/" + bodyFileName))
                    .replace("url", TestConfig.config.url()).replace("KEY", key);
        } catch (IOException e) {
            e.printStackTrace();
        }
        String templateId = gtd.generateRowId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_notifications_templates (id, name, date_entered, date_modified,
                            modified_user_id, created_by, description, deleted, assigned_user_id, body, body_html,type)
                            values (:id,:name,:date,:date,'1','1',:name,0,'1',:body,:body,'system');""")
                    .addParameter("id", templateId)
                    .addParameter("name", nameTemplate)
                    .addParameter("date", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("body", body)
                    .executeUpdate();
            connection.commit();
        }
        System.out.println("ID сгенерированного шаблона уведомления: " + templateId);
        return templateId;
    }

    public String createNotificationTemplate(String nameTemplate, String bodyFileName) {
        return createNotificationTemplate(nameTemplate, bodyFileName, "");
    }

    /**
     * Удалить шаблон фильтра (по ID пользователя)
     */
    public void deleteFilterTemplate(String idUser) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE saved_search SET deleted=1 WHERE assigned_user_id=:idUser;")
                    .addParameter("idUser", idUser)
                    .executeUpdate();
            connection.commit();
        }
    }

    public void deleteFilterTemplateByName(String idUser, String nameTemplate) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE saved_search SET deleted=1 WHERE assigned_user_id=:idUser and name =:name;")
                    .addParameter("idUser", idUser)
                    .addParameter("name", nameTemplate)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удалить шаблон вакансии c наименованием {templateName}
     */
    public void deleteVacancyTemplate(String templateName) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update hrpac_vacancy_template set deleted=1 WHERE name=:templateName;")
                    .addParameter("templateName", templateName)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить id задачи в планировщике c наименованием {name}
     */
    public String getSchedulerId(String name) {
        try (Connection connection = beginTransaction()) {
            return connection.createQuery("SELECT id FROM schedulers WHERE name=:name;")
                    .addParameter("name", name)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить id задачи в планировщике c наименованием {name}
     */
    public synchronized Integer getUniqueNumber() {
        try (Connection connection = beginTransaction()) {
            return connection.createQuery("SELECT serial_number FROM hrpac_number_coordination_vacancy;")
                    .executeScalar(Integer.class);
        }
    }

    /**
     * Получить id задачи в планировщике c наименованием {name}
     */
    public synchronized void setUniqueNumber(int number) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_number_coordination_vacancy SET serial_number=:number;")
                    .addParameter("number", number)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удалить значение линейного руководителя вакансии по ID записи {recordId}
     */
    public synchronized void deleteLineManagerInVacancy(String recordId) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_vacancy SET line_manager_id = NULL WHERE id = :recordId;")
                    .addParameter("recordId", recordId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Получить id этапа подбора {selectionStageName}
     */
    public String getIdSelectionStage(String selectionStageName) {
        try (Connection connection = beginTransaction()) {
            return connection.createQuery("SELECT id FROM hrpac_selection_stage WHERE name =:selectionStageName and deleted = 0;")
                    .addParameter("selectionStageName", selectionStageName)
                    .executeScalar(String.class);
        }
    }

    /**
     * Получить действия этапа подбора {selectionStageName}
     */
    public String getActionsSelectionStage(String selectionStageName) {
        try (Connection connection = beginTransaction()) {
            return connection.createQuery("SELECT selection_stage_actions FROM hrpac_selection_stage WHERE name =:selectionStageName and deleted = 0;")
                    .addParameter("selectionStageName", selectionStageName)
                    .executeScalar(String.class);
        }
    }

    /**
     * Записать действия в этап подбора {selectionStageName}
     */
    public void setActionsSelectionStage(String selectionStageName, String actions) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_selection_stage SET selection_stage_actions =:actions WHERE name =:selectionStageName and deleted = 0;;")
                    .addParameter("selectionStageName", selectionStageName)
                    .addParameter("actions", actions)
                    .executeUpdate();
            connection.commit();
        }
    }
    /**
     * Удалить действия из этапа подбора {selectionStageName}
     */
    public void deleteActionsSelectionStage(String selectionStageName) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_selection_stage SET selection_stage_actions = null WHERE name =:selectionStageName and deleted = 0;")
                    .addParameter("selectionStageName", selectionStageName)
                    .executeUpdate();
            connection.commit();
        }
    }

    @Getter
    public enum RequiredPosition {
        REQUIRED_TOP("required_top"),
        REQUIRED_BOTTOM("required_bottom"),
        NOT_REQUIRED_POSITION("not_required_position");

        private final String value;

        RequiredPosition(String value) {
            this.value = value;
        }
    }

    @Getter
    public enum ChecksTransferring {
        CHECK_EMAIL("^check_presence_of_candidate_email^"),
        CHECK_OUTBOUND_EMAIL("^check_presence_of_user_outbound_email^"),
        ALL_CHECKS("^check_presence_of_candidate_email^,^check_presence_of_user_outbound_email^");

        private final String value;

        ChecksTransferring(String value) {
            this.value = value;
        }
    }

    @Getter
    public enum SelectionStageEvent {
        NULL(""),
        CANDIDATE_QUESTIONNAIRE_HR("lkk_candidate_questionnaire_hr"),
        CANDIDATE_QUESTIONNAIRE_SECURITY("lkk_candidate_questionnaire");

        private final String value;

        SelectionStageEvent(String value) {
            this.value = value;
        }
    }

    @Getter
    public enum Module {
        CANDIDATES("HRPAC_CANDIDATES", "getcandidateview"),
        VACANCY("HRPAC_VACANCY", "get_vacancyview"),
        REPORTS("AOR_Reports", "detailview");

        private final String module;
        private final String action;

        Module(String module, String action) {
            this.module = module;
            this.action = action;
        }
    }


    @Getter
    public enum HrpacModule {
        HRPAC_CANDIDATES("HRPAC_CANDIDATES"),
        HRPAC_VACANCY("HRPAC_VACANCY");

        private final String name;

        HrpacModule(String name) {
            this.name = name;
        }
    }


    @Getter
    public enum QuestionType {
        LINE_ANSWER("Однострочный текст", "line_answer", false),
        BOOL_ANSWER("Флажок", "bool_answer", false),
        MULTIENUM_ANSWER("Множественный выбор", "multienum_answer", true),
        DATETIME_ANSWER("Дата и время", "datetime_answer", false),
        DATE_ANSWER("Дата", "date_answer", false),
        SCALE_ANSWER("Шкала (10 баллов)", "scale_answer", false);

        private final String nameQuestion;
        private final String typeQuestion;
        private final boolean answerOption;

        QuestionType(String nameQuestion, String typeQuestion, boolean answerOption) {
            this.nameQuestion = nameQuestion;
            this.typeQuestion = typeQuestion;
            this.answerOption = answerOption;
        }
    }

    @Getter
    public enum SavedSearch {
        MY_OPENED_VACANCY("YTo3OntzOjI2OiJjdXJyZW50X3VzZXJfb25seV9hZHZhbmNlZCI7czo0OiJ0cnVlIjtzOjM2OiJocnBhY192YWNhbmN5X3N0YXR1c2VzX2lkX2NfYWR2YW5jZWQiO2E6MTp7aTowO3M6MzY6IjFhZWU4N2MzLTM0YWUtNGNkMC0xODBkLTVkNzkxNTgwOWM5NSI7fXM6MTM6InNlYXJjaEZvcm1UYWIiO3M6MTU6ImFkdmFuY2VkX3NlYXJjaCI7czoxMToiZGlzcGxheU1vZGUiO3M6Mzoic3BhIjtzOjEzOiJzZWFyY2hfbW9kdWxlIjtzOjEzOiJIUlBBQ19WQUNBTkNZIjtzOjE5OiJzYXZlZF9zZWFyY2hfYWN0aW9uIjtzOjQ6InNhdmUiO3M6ODoiYWR2YW5jZWQiO2I6MTt9"),
        VACANCY_IN_PAUSED("YToxNzp7czoxMjoianNxb25fcmV0dXJuIjtzOjE6IjEiO3M6NjoidG9fcGRmIjtzOjQ6InRydWUiO3M6NToicXVlcnkiO3M6NDoidHJ1ZSI7czo5OiJzb3J0T3JkZXIiO3M6MzoiQVNDIjtzOjQ6Imx2c28iO3M6MzoiYXNjIjtzOjc6Im9yZGVyQnkiO3M6MTE6IkxPQ0FUSU9OX0lEIjtzOjM2OiJocnBhY192YWNhbmN5X3N0YXR1c2VzX2lkX2NfYWR2YW5jZWQiO2E6MTp7aTowO3M6MzY6IjgxNzYyMjgwLTJiYTMtNmEzNi1hZjY5LTVkOGNiMjUxZjVjMyI7fXM6MzU6InJhbmdlX2RhdGVfc3RhdHVzX21vZGlmaWVkX2FkdmFuY2VkIjtzOjExOiJbdGhpc195ZWFyXSI7czo0MjoiZGF0ZV9zdGF0dXNfbW9kaWZpZWRfYWR2YW5jZWRfcmFuZ2VfY2hvaWNlIjtzOjk6InRoaXNfeWVhciI7czozMzoiaHJwYWNfdmFjYW5jeV9uYW1lc19pZF9jX2FkdmFuY2VkIjtzOjA6IiI7czoxMzoic2VhcmNoX21vZHVsZSI7czoxMzoiSFJQQUNfVkFDQU5DWSI7czoxOToic2F2ZWRfc2VhcmNoX2FjdGlvbiI7czo0OiJzYXZlIjtzOjEzOiJzZWFyY2hGb3JtVGFiIjtzOjE1OiJhZHZhbmNlZF9zZWFyY2giO3M6MjY6ImN1cnJlbnRfdXNlcl9vbmx5X2FkdmFuY2VkIjtzOjE6IjAiO3M6MTM6Im1vZGVfYWR2YW5jZWQiO3M6MToiMCI7czozNToiSFJQQUNfVkFDQU5DWTJfSFJQQUNfVkFDQU5DWV9vZmZzZXQiO3M6MToiMCI7czo4OiJhZHZhbmNlZCI7YjoxO30="),
        EIGHTEEN_YEARS_IS_OLD_CANDIDATES("YToxNDp7czoxMjoianNxb25fcmV0dXJuIjtzOjE6IjEiO3M6NjoidG9fcGRmIjtzOjQ6InRydWUiO3M6NToicXVlcnkiO3M6NDoidHJ1ZSI7czo5OiJzb3J0T3JkZXIiO3M6MzoiQVNDIjtzOjQ6Imx2c28iO3M6MzoiYXNjIjtzOjc6Im9yZGVyQnkiO3M6MTA6IkVYUEVSSUVOQ0UiO3M6MTY6ImFnZV9taW5fYWR2YW5jZWQiO3M6MjoiMTgiO3M6MTk6ImV4cGVyaWVuY2VfYWR2YW5jZWQiO3M6MDoiIjtzOjM0OiJkYXRlX2VudGVyZWRfYWR2YW5jZWRfcmFuZ2VfY2hvaWNlIjtzOjE6Ij0iO3M6MTM6InNlYXJjaF9tb2R1bGUiO3M6MTY6IkhSUEFDX0NBTkRJREFURVMiO3M6MTk6InNhdmVkX3NlYXJjaF9hY3Rpb24iO3M6NDoic2F2ZSI7czoxMzoic2VhcmNoRm9ybVRhYiI7czoxNToiYWR2YW5jZWRfc2VhcmNoIjtzOjQxOiJIUlBBQ19DQU5ESURBVEVTMl9IUlBBQ19DQU5ESURBVEVTX29mZnNldCI7czoxOiIwIjtzOjg6ImFkdmFuY2VkIjtiOjE7fQ==");

        private final String filterContents;

        SavedSearch(String filterContents) {
            this.filterContents = filterContents;
        }

    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class NameId {

        @JsonProperty("id")
        private String id;

        @JsonProperty("name")
        private String name;
    }
}
