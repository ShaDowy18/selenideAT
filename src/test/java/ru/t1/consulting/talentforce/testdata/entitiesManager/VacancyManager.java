package ru.t1.consulting.talentforce.testdata.entitiesManager;

import io.qameta.allure.Step;
import lombok.Getter;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.config.TestConfig;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.testdata.faker.GeneratorTestData;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.t1.consulting.talentforce.utils.BooleanSmallintConverter.mapBooleanToSmallint;

/**
 * Класс для управления вакансиями
 */
public class VacancyManager extends DatabaseConnectionManager {

    public static List<String> massStages = sql.getSQLVacancies().getMassTransferFlag();

    /**
     * Создание вакансии по умолчанию (Открыта, рекрутер, 1)
     */
    public VacancyModel createVacancy() {
        return createVacancy(VacancyStatus.OPEN.getName(), sql.getSQLUsers().getAdmin().getId(), 1);
    }

    /**
     * Создание вакансии со статусом
     */
    public VacancyModel createVacancy(VacancyStatus status) {
        return createVacancy(status.getName(), sql.getSQLUsers().getAdmin().getId(), 1);
    }

    /**
     * Создание вакансии с пользователем
     */
    public VacancyModel createVacancy(UserModel user) {
        return createVacancy(VacancyStatus.OPEN.getName(), user.getId(), 1);
    }

    /**
     * Создание вакансии с количеством кандидатов
     */
    public VacancyModel createVacancy(int countCandidates) {
        return createVacancy(VacancyStatus.OPEN.getName(), sql.getSQLUsers().getAdmin().getId(), countCandidates);
    }

    /**
     * Создание вакансии со статусом + пользователем
     */
    public VacancyModel createVacancy(VacancyStatus status, UserModel user) {
        return createVacancy(status.getName(), user.getId(), 1);
    }

    /**
     * Создание вакансии со статусом + кол-вом кандидатом
     */
    public VacancyModel createVacancy(VacancyStatus status, int countCandidates) {
        return createVacancy(status.getName(), sql.getSQLUsers().getAdmin().getId(), countCandidates);
    }

    /**
     * Создание вакансии со статусом + пользователем + кол-вом кандидатом
     */
    public VacancyModel createVacancy(VacancyStatus status, UserModel user, int countCandidates) {
        return createVacancy(status.getName(), user.getId(), countCandidates);
    }

    /**
     * Возвращает модель созданной вакансии
     */
    public VacancyModel createVacancyModel(int uniqueNumber) {
        Integer salary = gtd.getSalary();
        SQL.NameId location = sql.getRandomCities();
        int experience = new GeneratorTestData().getValueX();
        int countVacancies = sql.getSQLVacancies().getTotalVacancyCount() + 1;
        SQL.NameId vacancyName = sql.getSQLVacancies().getRandomTitleVacancy();
        return VacancyModel.builder()
                .name(vacancyName.getName())
                .date_entered(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .date_modified(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .description("Работает? Не трогай.")
                .deleted(false)
                .hrpac_business_units_id_c(sql.getRandomBusinessUnit().getId())
                .hrpac_departments_id_c(sql.getSQLVacancies().getRandomDepartment().getId())
                .project_id_c(sql.getRandomProject().getId())
                .hrpac_cities_id_c(location.getId())
                .user_id_c("1")
                .user_id1_c("1")
                .user_id2_c("1")
                .salary_min(BigDecimal.valueOf(salary - 5000))
                .salary_max(BigDecimal.valueOf(salary + 5000))
                .currency_id("-99")
                .stack("java")
                .hrpac_vacancy_names_id_c(vacancyName.getId())
                .grade("^grade2^")
                .reason_for_opening_id(sql.getSQLVacancies().getRandomReasonForOpening().getId())
                .vacansy_url("")
                .test_url("https://stage.hr.tsconsulting.com/entryPoint/sqlAssessment/")
                .hrpac_vacancy_difficulty_level_id(sql.getVacancyDifficultLevel().getId())
                .office_job(true)
                .office_adress(location.getName())
                .remote_job(true)
                .job_experience_from(String.valueOf(experience))
                .job_experience_to(String.valueOf(experience + 1))
                .bonuses(true)
                .frequency("10%")
                .external_customer(true)
                .demands("Охота на баги.")
                .external_customer_contact("Автотест")
                .line_manager_id("1")
                .date_status_modified(Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                .direction_section("auto_testing")
                .hrpac_vacancy_user_name(String.valueOf(countVacancies))
                .publication(true)
                .template_id(sql.getRandomPDFTemplate().getId())
                .vacancy_number(uniqueNumber)
                .isconfidential(false)
                .vacancy_type(VacancyType.REGULAR.toString())
                .build();
    }

    @Step("Создание вакансии")
    public VacancyModel createVacancy(String status, final String vacancyAuthorId, int countPosition) {
        String idStatus = sql.getSQLVacancies().getIdStatusVacancy(status);
        String idVacancy = gtd.generateRowId();
        int uniqueNumber = sql.getUniqueNumber() + 1;
        VacancyModel vacancyModel = createVacancyModel(uniqueNumber);
        vacancyModel.setId(idVacancy);
        vacancyModel.setHrpac_vacancy_statuses_id_c(idStatus);
        vacancyModel.setAmount(countPosition);
        vacancyModel.setTotal_amount(countPosition);
        vacancyModel.setModified_user_id(vacancyAuthorId);
        vacancyModel.setCreated_by(vacancyAuthorId);
        vacancyModel.setAssigned_user_id(vacancyAuthorId);
        vacancyModel.setVacansy_url(TestConfig.config.urlProxy() + "/index.php?entryPoint=VacancyEntrypoint&vacancyId=" + idVacancy);
        String stagesTemplateId = vacancyManager.createStageTemplate(vacancyModel.getHrpac_vacancy_user_name());
        try (Connection connection = beginTransaction()) {
            connection
                    .createQuery(
                            """
                                    INSERT INTO hrpac_vacancy (id,name,date_entered,date_modified,modified_user_id,created_by,description,deleted,assigned_user_id,hrpac_business_units_id_c,hrpac_departments_id_c,
                                    project_id_c,hrpac_cities_id_c,user_id_c,user_id1_c,hrpac_vacancy_statuses_id_c,salary_min,salary_max,currency_id,amount,stack,hrpac_vacancy_names_id_c,grade,
                                    reason_for_opening_id,vacansy_url,test_url,hrpac_vacancy_difficulty_level_id,office_job,office_adress,remote_job,job_experience_from,job_experience_to,bonuses,frequency,
                                    external_customer,demands,external_customer_contact,line_manager_id,date_status_modified,direction_section,hrpac_vacancy_user_name,total_amount,publication,template_id,vacancy_number, vacancy_type, isconfidential)
                                    values (:id,:name,:date_entered,:date_modified,:modified_user_id,:created_by,:description,:deleted,:assigned_user_id,:hrpac_business_units_id_c,:hrpac_departments_id_c,
                                    :project_id_c,:hrpac_cities_id_c,:user_id_c,:user_id1_c,:hrpac_vacancy_statuses_id_c,:salary_min,:salary_max,:currency_id,:amount,:stack,:hrpac_vacancy_names_id_c,:grade,
                                    :reason_for_opening_id,:vacansy_url,:test_url,:hrpac_vacancy_difficulty_level_id,:office_job,:office_adress,:remote_job,:job_experience_from,:job_experience_to,:bonuses,:frequency,
                                    :external_customer,:demands,:external_customer_contact,:line_manager_id,:date_status_modified,:direction_section,:hrpac_vacancy_user_name,:total_amount,
                                    :publication,:template_id,:vacancy_number,:vacancy_type,:isconfidential)""")
                    .bind(vacancyModel)
                    .executeUpdate();
            connection.commit();
        }
        setStageTemplate(idVacancy, stagesTemplateId);
        addKeySkill(idVacancy);
        addDesirableSkill(idVacancy);
        addAdditionalRecruiters(idVacancy);
        addAdditionalManagers(idVacancy);
        addSpectators(idVacancy);
        addTechnicalExperts(idVacancy);
        testMessageForHistory(idVacancy, vacancyAuthorId);
        if (!status.equals(VacancyStatus.NEW.getName())) {
            for (int i = 0; i < countPosition; i++) {
                addPositionStatus(idVacancy, vacancyAuthorId, "opened", i);
            }
        }
        if (status.equals(VacancyStatus.ON_PAUSE.getName()))
            changePositionStatusToPause(idVacancy);
        if (status.equals(VacancyStatus.CANCELED.getName()) || status.equals(VacancyStatus.CLOSED.getName()))
            changePositionStatusToCancel(idVacancy);
        sql.setUniqueNumber(uniqueNumber);
        System.out.println("ID сгенерированной вакансии: " + idVacancy);
        return vacancyModel;
    }

    /**
     * Создать шаблон вакансии
     */
    public VacancyModel createVacancyTemplate(String vacancyTemplateName) {
        Timestamp currentDate = Timestamp.valueOf(LocalDateTime.now().minusHours(3));
        // todo убрать хардкод, создание шаблона через апи
        String param = "eyJkYXRlX21vZGlmaWVkIjoiIiwiY3JlYXRlZF9ieV9uYW1lIjoiU3RhbnRvbiBFZHdhcmQiLCJkZXNjcmlwdGlvbiI6IiZsdDtwJmd0O1x1MDQxMFx1MDQzMlx1MDQ0Mlx1MDQzZVx1MDQ0Mlx1MDQzNVx1MDQ0MVx1MDQ0Mlx1MDQzOFx1MDQ0Mlx1MDQ0YyZsdDtcL3AmZ3Q7IiwiYXNzaWduZWRfdXNlcl9uYW1lIjoiU3RhbnRvbiBFZHdhcmQiLCJjb25uZWN0X2NhcmVlcl9wYWdlX2luc3RydWN0aW9uIjoiW29iamVjdCBPYmplY3RdIiwiaHJwYWNfYnVzaW5lc3NfdW5pdHNfaWRfYyI6Ijg0ZWIyYTYzLTFhNmYtZmY5ZC0wOTYwLTYxNDgzZjc5ODBjYSIsImJ1c2luZXNzX3VuaXRfaWQiOiJcdTA0MTFcdTA0MzhcdTA0MzdcdTA0M2RcdTA0MzVcdTA0NDEgXHUwNDRlXHUwNDNkXHUwNDM4XHUwNDQyIEEiLCJocnBhY19kZXBhcnRtZW50c19pZF9jIjoiNWFlMmUyNzUtNzAxZi02OTE1LTY5ZDgtNjE2ZDcwZTc1NWY1IiwibGFzdF9hY3Rpdml0eV9kYXRlIjoiIiwiZGVwYXJ0bWVudF9pZCI6Ilx1MDQxOFx1MDQyMiBcdTA0M2VcdTA0NDJcdTA0MzRcdTA0MzVcdTA0M2IiLCJwcm9qZWN0X2lkX2MiOiI5M2QyZWRiMy05ODc1LTJmMTktZGJhZC02MTZkNzFjNWFhMDEiLCJwcm9qZWN0X2xpbmtfaWQiOiJUYWxlbnRGb3JjZSIsInByb2plY3RfZGVzY3JpcHRpb25faWQiOiIiLCJocnBhY19jaXRpZXNfaWRfYyI6ImYyNGM3MjY3LTE0MTctMjUwYy01MzQ5LTg4NWY4MmI1Y2VmZiIsImxvY2F0aW9uX2lkIjoiXHUwNDEyXHUwNDNiXHUwNDMwXHUwNDM0XHUwNDM4XHUwNDMyXHUwNDNlXHUwNDQxXHUwNDQyXHUwNDNlXHUwNDNhIiwic3RhZ2VfdGVtcGxhdGVzX25hbWUiOiJcdTA0MWVcdTA0NDFcdTA0M2RcdTA0M2VcdTA0MzJcdTA0M2RcdTA0M2VcdTA0MzkgXHUwNDQ4XHUwNDMwXHUwNDMxXHUwNDNiXHUwNDNlXHUwNDNkIiwic3RhZ2VfdGVtcGxhdGVzX2lkIjoiNzBjZmJjMzktNmUwMC1mNWFkLWZiMjItNWRlNTE1Zjk5YjQwIiwidXNlcl9pZF9jIjoiMSIsIm1hbmFnZXJfaWQiOiJBZG1pbmlzdHJhdG9yIEFkbWluIGFkbWluIiwidXNlcl9pZDFfYyI6ImI3MjVmMjgzLTg3NmEtZjBlMi1hMDY4LTYzZGFhMTM1ODYxNSIsInN1cGVydmlzb3JfaWQiOiIiLCJsaW5lX21hbmFnZXJfbmFtZSI6IkFkbWluaXN0cmF0b3IgQWRtaW4gYWRtaW4iLCJsaW5lX21hbmFnZXJfaWQiOiIxIiwic2FsYXJ5X21pbiI6IjEwMDAwMCIsInNhbGFyeV9tYXgiOiIyMDAwMDAiLCJjdXJyZW5jeV9pZCI6Ii05OSIsImFtb3VudCI6IjEiLCJzdGFjayI6IiIsImRhdGVfYWNjZXB0IjoiIiwiZGF0ZV9nb2luZyI6IiIsImhycGFjX3ZhY2FuY3lfbmFtZXNfaWRfYyI6ImFmOTMwN2RhLTNjYmEtZTVlYS02ZmFiLTYxNjdlNjUxZDE5YiIsIm5hbWVfaWQiOiJcdTA0MTNcdTA0M2JcdTA0MzBcdTA0MzJcdTA0M2RcdTA0NGJcdTA0MzkgXHUwNDMxXHUwNDQzXHUwNDQ1XHUwNDMzXHUwNDMwXHUwNDNiXHUwNDQyXHUwNDM1XHUwNDQwIiwib3RoZXJfbmFtZSI6IiIsImdyYWRlIjoiZ3JhZGUzIiwiYWRkaXRpb25hbF9tYW5hZ2Vyc19pZHMiOlsiIl0sImFkZGl0aW9uYWxfbWFuYWdlcnNfaWRzX3ZhbCI6IiIsImFkZGl0aW9uYWxfYXNzaWduZWRfaWRzIjpbIjEiXSwiYWRkaXRpb25hbF9hc3NpZ25lZF9pZHNfdmFsIjoiIiwic3BlY3RhdG9yc19pZHMiOlsiIl0sInNwZWN0YXRvcnNfaWRzX3ZhbCI6IiIsInJlYXNvbl9mb3Jfb3BlbmluZ19pZCI6IjZjMTUwMmNkLTdjZjItZmExYi0xYWM3LTVlNzg4ZTk1M2I4YiIsInJlYXNvbl9mb3Jfb3BlbmluZyI6Ilx1MDQxN1x1MDQzMFx1MDQzY1x1MDQzNVx1MDQzZFx1MDQzMCIsInByb2dyZXNiYXIiOiIiLCJ2YWNhbnN5X3VybCI6Imh0dHBzOlwvXC9hdXRvdGVzdHMudGFsZW50Zm9yY2UucnVcL2luZGV4LnBocD9lbnRyeVBvaW50PVZhY2FuY3lFbnRyeXBvaW50JnZhY2FuY3lJZD03MDM3NzdjZi04NDM1LWUxYmYtNGMwZS02NDY0YTdlODc1YmIiLCJ0ZXN0X3VybCI6IiIsImFtb3VudF9maW5hbCI6IiIsInRvdGFsX2Ftb3VudCI6IiIsInN0YWNrX3NraWxsc19pZHMiOlsiNmIyZTYyNGQtZWYyYS1hMjY3LWM5ZjktNWVmMDk4ZWNjYmI1IiwiY2UzZGQ3ZTUtZDE2OS0yMTc0LWNhNTMtNWVmMDk4OTM5OGYwIl0sInN0YWNrX3NraWxsc19pZHNfdmFsIjoiIiwiZGVzaXJhYmxlX3NraWxsc19pZHMiOlsiOTY4ODAyOTQtMDU4Zi01NWM0LWQyOTUtNWYzNGY2NDEyZmFmIiwiYjc0NDJhZGItNGE3NS03ZDBkLTk0Y2ItNWVmMDk4MDkwZTkwIl0sImRlc2lyYWJsZV9za2lsbHNfaWRzX3ZhbCI6IiIsImhycGFjX3ZhY2FuY3lfZGlmZmljdWx0eV9sZXZlbF9pZCI6IjNlOThlYmJiLTJjMjItNjg4Mi00YmQ4LTVmMTgwZjUzMTJlMyIsImhycGFjX3ZhY2FuY3lfZGlmZmljdWx0eV9sZXZlbF9uYW1lIjoiXHUwNDExXHUwNDMwXHUwNDM3XHUwNDNlXHUwNDMyXHUwNDMwXHUwNDRmIiwiaHJwYWNfdmFjYW5jeV90ZW1wbGF0ZV9pZCI6IiIsImhycGFjX3ZhY2FuY3lfdGVtcGxhdGVfbmFtZSI6IiIsIm9mZmljZV9qb2IiOiIxIiwib2ZmaWNlX2FkcmVzcyI6Ilx1MDQxY1x1MDQzZVx1MDQ0MVx1MDQzYVx1MDQzMlx1MDQzMCIsInJlbW90ZV9qb2IiOiIiLCJwdWJsaWNhdGlvbiI6IjEiLCJqb2JfZXhwZXJpZW5jZV9mcm9tIjoiMSIsImpvYl9leHBlcmllbmNlX3RvIjoiMyIsImJvbnVzZXMiOiIxIiwiZnJlcXVlbmN5IjoiMzAwMDAwIiwiZXh0ZXJuYWxfY3VzdG9tZXIiOiIxIiwiZGVtYW5kcyI6IiZsdDtwJmd0O1x1MDQxZVx1MDQ0Mlx1MDQzYlx1MDQzMFx1MDQzNFx1MDQzYVx1MDQzMCBcdTA0M2FcdTA0M2VcdTA0MzRcdTA0MzAgXHUyMDE0IFx1MDQ0ZFx1MDQ0Mlx1MDQzZSBcdTA0M2FcdTA0MzBcdTA0M2EgXHUwNDNlXHUwNDQ1XHUwNDNlXHUwNDQyXHUwNDMwLiBcdTA0MWVcdTA0NDVcdTA0M2VcdTA0NDJcdTA0MzAgXHUwNDNkXHUwNDMwIFx1MDQzMVx1MDQzMFx1MDQzM1x1MDQzOC4mbHQ7XC9wJmd0OyIsImV4dGVybmFsX2N1c3RvbWVyX2NvbnRhY3QiOiJcdTA0MTdcdTA0MzBcdTA0M2FcdTA0MzBcdTA0MzdcdTA0NDdcdTA0MzhcdTA0M2EiLCJ0ZWNobmljYWxfZXhwZXJ0c19pZHMiOlsiMSJdLCJ0ZWNobmljYWxfZXhwZXJ0c19pZHNfdmFsIjoiIiwiaHJfYnBfaWRzIjpbIiJdLCJocl9icF9pZHNfdmFsIjoiIiwiY2JfZW1wbG95ZWVfaWRzIjpbIiJdLCJjYl9lbXBsb3llZV9pZHNfdmFsIjoiIiwiam9iX2V4cGVyaWVuY2VfZ3JvdXAiOiIiLCJzYWxhcnlfZ3JvdXAiOiIiLCJjdXN0b21lcl9ncm91cCI6IiIsImpvYl9tb2RlX2dyb3VwIjoiIiwidGVtcGxhdGVfaWQiOiJlMDExZDljNS00Nzc5LTA0MzYtZjZlZC02MjQ1YmRlODEyZWYiLCJ0ZW1wbGF0ZV9uYW1lIjoiXHUwNDFhXHUwNDMwXHUwNDQwXHUwNDRjXHUwNDM1XHUwNDQwXHUwNDNkXHUwNDMwXHUwNDRmIFx1MDQ0MVx1MDQ0Mlx1MDQ0MFx1MDQzMFx1MDQzZFx1MDQzOFx1MDQ0Nlx1MDQzMC4gXHUwNDIzXHUwNDNkXHUwNDM4XHUwNDMyXHUwNDM1XHUwNDQwXHUwNDQxXHUwNDMwXHUwNDNiXHUwNDRjXHUwNDNkXHUwNDMwXHUwNDRmIiwicHVibGlzaGVkX3ZhY2FuY2llcyI6IiIsImhycGFjX3ZhY2FuY3lfbmFtZV91cyI6IiIsImhycGFjX3ZhY2FuY3lfYnVzaW5lc3NfdW5pdHNfdXMiOiIiLCJocnBhY192YWNhbmN5X2RlcGFydG1lbnRzX3VzIjoiIiwiaHJwYWNfdmFjYW5jeV9wcm9qZWN0c191cyI6IiIsImhycGFjX3ZhY2FuY3lfc3VwZXJ2aXNvcl91cyI6IiIsImRhdGVfc3RhdHVzX21vZGlmaWVkIjoiIiwiZGlyZWN0aW9uX3NlY3Rpb24iOiJhdXRvX3Rlc3RpbmciLCJocnBhY192YWNhbmN5X3VzZXJfbmFtZSI6Ilx1MDQxMlx1MDQzMFx1MDQzYVx1MDQzMFx1MDQzZFx1MDQ0MVx1MDQzOFx1MDQ0ZiBcdTA0MzhcdTA0MzcgXHUwNDQ4XHUwNDMwXHUwNDMxXHUwNDNiXHUwNDNlXHUwNDNkXHUwNDMwIiwibWFubmluZ190YWJsZV9pZCI6IiIsIm1hbm5pbmdfdGFibGVfbmFtZSI6IiIsImhycGFjX3N1YmRpdmlzaW9uX2lkIjoiIiwiaHJwYWNfc3ViZGl2aXNpb25fbmFtZSI6IiIsImhycGFjX2Nvb3JkaW5hdGlvbl9yZXF1ZXN0X2lkIjoiIiwiaHJwYWNfY29vcmRpbmF0aW9uX3JlcXVlc3RfbmFtZSI6IiJ9";
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_vacancy_template (id, name, date_entered, modified_user_id, created_by, deleted,
                            assigned_user_id, hrpac_cities_id_c, cached_vars)
                            values (:id, :name, :currentDate, '1', '1', 0,
                            '1','77f28e78-fccb-ac0c-8759-5d7919a2be4e', :param)""")
                    .addParameter("id", gtd.generateRowId())
                    .addParameter("name", vacancyTemplateName)
                    .addParameter("currentDate", currentDate)
                    .addParameter("param", param)
                    .executeUpdate();
            connection.commit();
        }
        // значение, из переменной param:
        return VacancyModel.builder()
                .name("Главный бухгалтер")
                .description("Автотестить")
                .hrpac_business_units_id_c("84eb2a63-1a6f-ff9d-0960-61483f7980ca")
                .hrpac_departments_id_c("5ae2e275-701f-6915-69d8-616d70e755f5")
                .project_id_c("93d2edb3-9875-2f19-dbad-616d71c5aa01")
                .hrpac_cities_id_c("f24c7267-1417-250c-5349-885f82b5ceff")
                .user_id_c("1")
                .user_id1_c("b725f283-876a-f0e2-a068-63daa1358615")
                .user_id2_c("1")
                .salary_min(BigDecimal.valueOf(100000))
                .salary_max(BigDecimal.valueOf(200000))
                .currency_id("-99")
                .hrpac_vacancy_names_id_c("b300f6ea-b02d-7891-c6ba-64144c942b5e")
                .grade("grade3")
                .reason_for_opening_id("6c1502cd-7cf2-fa1b-1ac7-5e788e953b8b")
                .hrpac_vacancy_difficulty_level_id("3e98ebbb-2c22-6882-4bd8-5f180f5312e3")
                .office_job(true)
                .office_adress("Москва")
                .remote_job(false)
                .job_experience_from("1")
                .job_experience_to("3")
                .bonuses(true)
                .frequency("300000")
                .external_customer(true)
                .demands("Отладка кода — это как охота. Охота на баги.")
                .external_customer_contact("Заказчик")
                .line_manager_id("1")
                .direction_section("auto_testing")
                .hrpac_vacancy_user_name("Вакансия из шаблона")
                .publication(true)
                .template_id("e011d9c5-4779-0436-f6ed-6245bde812ef")
                .build();
    }

    /**
     * Устанавливает Шаблон этапов подбора на вакансии
     */
    public void setStageTemplate(String idVacancy, String stagesTemplateId) {
        int count = sql.getSQLCandidates().getNumberOfCandidatesOnVacancy(idVacancy);
        assertThat(count).as("К вакансии привязан кандидат. Изменение шаблона этапов подбора невозможно!")
                .isEqualTo(0);
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            update stage_templates_hrpac_vacancy set deleted=1 where hrpac_vacancy_id=:idVacancy""")
                    .addParameter("idVacancy", idVacancy)
                    .executeUpdate();
            connection
                    .createQuery(
                            """
                                    INSERT INTO stage_templates_hrpac_vacancy (id,date_modified,deleted,stage_templates_id,hrpac_vacancy_id)
                                    values (:id,:date_modified,:deleted,:stage_templates_id,:hrpac_vacancy_id)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .addParameter("stage_templates_id", stagesTemplateId)
                    .addParameter("hrpac_vacancy_id", idVacancy)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Установить рекрутера на вакансии
     */
    public void setAssignedUser(final String idVacancy, final String userId) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE hrpac_vacancy SET assigned_user_id=:userId WHERE id=:idVacancy""")
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("userId", userId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удалить рекрутера на вакансии
     */
    public void deleteAssignedUser(final String idVacancy) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE hrpac_vacancy SET assigned_user_id='' WHERE id=:idVacancy""")
                    .addParameter("idVacancy", idVacancy)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Установить Директор проекта/Руководитель проекта на вакансии
     */
    public void setProjectDirector(String idVacancy, String idUser) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE hrpac_vacancy SET user_id_c=:idUser WHERE id=:idVacancy""")
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("idUser", idUser)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Установить Директор БЮ/Зам. директора БЮ на вакансию по ее ID: {idVacancy}")
     */
    public void setVacancyBUDirector(String idVacancy, String userId) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_vacancy SET user_id1_c =:userId WHERE id=:idVacancy")
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("userId", userId)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавить ключевой навык
     */
    public void addKeySkill(final String idVacancy) {
        String idSkill = sql.getRandomSkill().getId();
        while (sql.getSQLVacancies().checkSkillOnVacancy(idVacancy, idSkill))
            idSkill = sql.getRandomSkill().getId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery(
                            """
                                    INSERT INTO hrpac_skills_hrpac_vacancy (id,date_modified,deleted,hrpac_skills_id,hrpac_vacancy_id,skill_type)
                                    values (:id,:date_modified,:deleted,:hrpac_skills_id,:hrpac_vacancy_id,:skill_type)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .addParameter("hrpac_skills_id", idSkill)
                    .addParameter("hrpac_vacancy_id", idVacancy)
                    .addParameter("skill_type", "desirable")
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавить желательный навык
     */
    public void addDesirableSkill(final String idVacancy) {
        String idSkill = sql.getRandomSkill().getId();
        while (sql.getSQLVacancies().checkSkillOnVacancy(idVacancy, idSkill))
            idSkill = sql.getRandomSkill().getId();
        try (Connection connection = beginTransaction()) {
            connection.createQuery(
                            """
                                    INSERT INTO hrpac_skills_hrpac_vacancy (id,date_modified,deleted,hrpac_skills_id,hrpac_vacancy_id,skill_type)
                                    values (:id,:date_modified,:deleted,:hrpac_skills_id,:hrpac_vacancy_id,:skill_type)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .addParameter("hrpac_skills_id", idSkill)
                    .addParameter("hrpac_vacancy_id", idVacancy)
                    .addParameter("skill_type", "stack")
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавить ключевой навык
     */
    public void addGrade(VacancyModel vacancy, Grades... grades) {
        List<String> gradeList = new ArrayList<>();
        Arrays.stream(grades).forEach(el -> gradeList.add("^" + el.sqlGrade + "^"));
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE hrpac_vacancy SET grade = :grade WHERE id = :id;""")
                    .addParameter("id", vacancy.getId())
                    .addParameter("grade", String.join(",", gradeList))
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавить допольнительного менеджера
     */
    public void addAdditionalManagers(final String idVacancy) {
        addUser(idVacancy, "additional_managers");
    }

    /**
     * Добавить допольнительного рекрутера
     */
    public void addAdditionalRecruiters(final String idVacancy) {
        addUser(idVacancy, "additional_assigned");
    }

    /**
     * Добавить дополнительного рекрутера на вакансии
     */
    public void addAdditionalRecruiters(String idVacancy, String userId) {
        if (sql.getSQLVacancies().checkUserOnVacancyAsAddRecruiter(idVacancy, userId))
            System.out.println("Пользователь уже является дополнительным рекрутером");
        else {
            try (Connection connection = beginTransaction()) {
                connection.createQuery("""
                                INSERT INTO user_ram (id,date_modified,deleted,user_id_c,parent_type,parent_id)
                                values (:id,:date_modified,:deleted,:user_id_c,'additional_assigned',:parent_id)""")
                        .addParameter("id", UUID.randomUUID().toString())
                        .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                        .addParameter("deleted", mapBooleanToSmallint(false))
                        .addParameter("user_id_c", userId)
                        .addParameter("parent_id", idVacancy)
                        .executeUpdate();
                connection.commit();
            }
        }
    }

    /**
     * Добавить наблюдателя
     */
    public void addSpectators(final String idVacancy) {
        addUser(idVacancy, "spectators");
    }

    /**
     * Добавить технического эксперта
     */
    public void addTechnicalExperts(final String idVacancy) {
        addUser(idVacancy, "technical_experts");
    }

    private void addUser(final String idVacancy, String parentType) {
        String idUSer = sql.getSQLUsers().getRandomUser();
        int i = 0;
        while (sql.getSQLVacancies().checkUserOnVacancy(idVacancy, idUSer) && i < 10) {
            idUSer = sql.getSQLUsers().getRandomUser();
            i++;
        }
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO user_ram (id,date_modified,deleted,user_id_c,parent_type,parent_id)
                            values (:id,:date_modified,:deleted,:user_id_c,:parent_type,:parent_id)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .addParameter("user_id_c", idUSer)
                    .addParameter("parent_type", parentType)
                    .addParameter("parent_id", idVacancy)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Удалить линейного руководителя на вакансии
     */
    public void deleteLineManager(VacancyModel vacancy) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_vacancy set line_manager_id = null WHERE id = :id;")
                    .addParameter("id", vacancy.getId())
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавление комментария с типом
     *
     * @param toRecruiter: true - Виден только рекрутерам, false - Видем всем
     * @deprecated - сервис комментариев переведен на микро-сервисную архитектуру
     */
    @Deprecated
    public void addComment(final String idCandidate, boolean toRecruiter) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery(
                            """
                                    INSERT INTO hrpac_comments (id,date_entered,date_modified,modified_user_id,created_by,deleted,assigned_user_id,text,to_recruits,parent_type,parent_id,to_security_service)
                                    values (:id,:date_entered,:date_modified,:modified_user_id,:created_by,:deleted,:assigned_user_id,:text,:to_recruits,:parent_type,:parent_id,:to_security_service)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date_entered", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("modified_user_id", 1)
                    .addParameter("created_by", 1)
                    .addParameter("deleted", 0)
                    .addParameter("assigned_user_id", 1)
                    .addParameter("text", "<p>Тестовый комментарий</p>")
                    .addParameter("to_recruits", mapBooleanToSmallint(toRecruiter))
                    .addParameter("parent_type", "HRPAC_VACANCY")
                    .addParameter("parent_id", idCandidate)
                    .addParameter("to_security_service", 0)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Запись в "Историю" на странице вакансии о добавлении кандидата к вакансии
     */
    public void recordAddingOnVacancy(final String idCandidate, final String idVacancy, final String idUSer) {
        String fio = sql.getSQLCandidates().getCandidateByID(idCandidate).getName();
        String description = "К вакансии добавлен кандидат <b>" + fio + "</b>";
        try (Connection connection = beginTransaction()) {
            connection.createQuery(
                            """
                                    INSERT INTO hrpac_vacancy_audit (id,parent_id,date_created,created_by,field_name,data_type,after_value_string,before_value_text,after_value_text)
                                    values (:id,:parent_id,:date_created,:created_by,:field_name,:data_type,:after_value_string,:before_value_text,:after_value_text)""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("parent_id", idVacancy)
                    .addParameter("date_created", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("created_by", idUSer)
                    .addParameter("field_name", "candidate_ids_list")
                    .addParameter("data_type", "custom_string")
                    .addParameter("after_value_string", idCandidate)
                    .addParameter("before_value_text", description)
                    .addParameter("after_value_text", description)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Апдейт поля hrpac_vacancy_statuses_id_c в таблице hrpac_vacancy.
     *
     * @param vacancyStatus - Перевод Вакансии в статус.
     * @param idVacancy     - id Вакансии, статус которой необходимо изменить.
     */
    public void updateVacancyStatusById(String vacancyStatus, final String idVacancy) {
        String idStatus = sql.getSQLVacancies().getIdStatusVacancy(vacancyStatus);
        try (Connection connection = beginTransaction()) {
            connection
                    .createQuery(
                            "UPDATE hrpac_vacancy SET hrpac_vacancy_statuses_id_c = :idStatus WHERE id = :idVacancy")
                    .addParameter("idStatus", idStatus)
                    .addParameter("idVacancy", idVacancy)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Тестовое сообщение для вкладки "История"
     */
    public void testMessageForHistory(final String idVacancy, String idUser) {
        String description = "Тестовое сообщение. Вакансия была сгенерирована из случайных значений Базы данных.";
        try (Connection connection = beginTransaction()) {
            connection.createQuery(
                            """
                                    INSERT INTO hrpac_vacancy_audit (id,parent_id,date_created,created_by,data_type,after_value_string,after_value_text,before_value_text)
                                    VALUES (:id,:parent_id,:date_created,:created_by,:data_type,:after_value_string,:after_value_text,:before_value_text);""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("parent_id", idVacancy)
                    .addParameter("date_created", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("created_by", idUser)
                    .addParameter("data_type", "custom_string")
                    .addParameter("after_value_string", description)
                    .addParameter("after_value_text", description)
                    .addParameter("before_value_text", description)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Добавление данных в таблицу статуса позиций
     */
    public void addPositionStatus(String idVacancy, String idUser, String action, int secondOffset) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery(
                            """
                                    INSERT into hrpac_vacancy_positions(id, date_entered, date_modified, modified_user_id, created_by, deleted,vacancy_id, action)
                                    values (:id, :date_modified, :date_modified, :modified_user_id, :modified_user_id, :deleted, :vacancy_id, :action);""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date_modified",
                            Timestamp.valueOf(LocalDateTime.now().minusHours(3).plusMinutes(secondOffset)))
                    .addParameter("modified_user_id", idUser)
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .addParameter("vacancy_id", idVacancy)
                    .addParameter("action", action)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Перевести позиции вакансии в статус "paused"
     */
    public void changePositionStatusToPause(String idVacancy) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE  hrpac_vacancy_positions set action = 'paused'
                            WHERE vacancy_id =:idVacancy and action != 'closed' and action != 'cancelled';""")
                    .addParameter("idVacancy", idVacancy)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Перевести позиции вакансии в статус "cancelled"
     */
    public void changePositionStatusToCancel(String idVacancy) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE  hrpac_vacancy_positions set action = 'cancelled'
                            WHERE vacancy_id =:idVacancy and action != 'closed' and action != 'cancelled';""")
                    .addParameter("idVacancy", idVacancy)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Отменить позиции на вакансии
     */
    public void cancelPositionVacancy(String idVacancy, String idUser, int countCancelPosition) {
        int maxCount = sql.getSQLVacancies().getCountOpenPositions(idVacancy);
        if (maxCount < countCancelPosition)
            countCancelPosition = maxCount;
        int newTotalAmount = maxCount - countCancelPosition;
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            WITH cte AS (
                              SELECT *
                              FROM hrpac_vacancy_positions
                              WHERE vacancy_id = :idVacancy
                                AND action NOT IN ('closed', 'cancelled')
                              LIMIT :countCancelPosition
                            )
                            UPDATE hrpac_vacancy_positions AS hvp
                            SET action = 'cancelled'
                            FROM cte
                            WHERE hvp.vacancy_id = cte.vacancy_id
                              AND hvp.action NOT IN ('closed', 'cancelled');""")
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("countCancelPosition", countCancelPosition)
                    .executeUpdate();
            connection.createQuery("UPDATE hrpac_vacancy set total_amount = :newTotalAmount WHERE id =:idVacancy")
                    .addParameter("idVacancy", idVacancy)
                    .addParameter("newTotalAmount", newTotalAmount)
                    .executeUpdate();
            connection.createQuery(
                            """
                                    INSERT into hrpac_amount_vacancy (id, name, date_entered, date_modified, modified_user_id, created_by, deleted, addition_amount, hrpac_vacancy_id_c)
                                    values (:id, :vacancy_id, :date_modified, :date_modified, :created_by, :created_by, :deleted, :countCancelPosition, :vacancy_id);""")
                    .addParameter("id", UUID.randomUUID().toString())
                    .addParameter("date_modified", Timestamp.valueOf(LocalDateTime.now().minusHours(3)))
                    .addParameter("created_by", idUser)
                    .addParameter("deleted", mapBooleanToSmallint(false))
                    .addParameter("vacancy_id", idVacancy)
                    .addParameter("countCancelPosition", countCancelPosition * -1)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Установить "Бизнес Юнит
     */
    public void setBusinessUnit(VacancyModel vacancy, String nameBusinessUnit) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE  hrpac_vacancy SET hrpac_business_units_id_c = :idBusinessUnit WHERE id =:idVacancy;""")
                    .addParameter("idVacancy", vacancy.getId())
                    .addParameter("idBusinessUnit", sql.getSQLVacancies().getBusinessUnit(nameBusinessUnit))
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Создание "Шаблона этапов подбора
     */
    public String createStageTemplate(String nameTemplate) {
        String idTemplate = gtd.generateRowId();
        List<String> listStages = new ArrayList<>(List.of(
                "723e93e2-403c-d04e-7716-5dd4de4c71d9", // Добавлен
                "e30b0c3e-b194-4f73-7437-5dca5585cf98", // Телефонное интервью
                "1deb66a5-b755-38eb-c46d-5dca5504e40a", // Резюме у Заказчика
                "5b8ea558-f775-8112-d2e4-5dca55c6118b", // Тестовое задание
                "1e9c4679-bc61-ee9b-1a20-5e296c9221a8", // Интервью с внут. зак.
                "da56c3d2-4b84-d4f6-9a52-5dca56f7b688", // Оффер
                "6e7877bf-3d21-0cf0-58d4-5f05dccb736d", // Служба безопасности
                sql.getSQLSelectionStage()
                        .getStageDocumentsCollectionId(), // Сбор документов
                "d9d3cffc-8ec0-9ba4-74a9-5dca56460314", // Подготовка к выходу
                "c0520b32-f7ea-858b-4ca6-5dca56388157", // Принят
                "b91e9eba-efd0-7cd6-1c99-5dca5619aaf8") // Отказ
        );
        try (Connection connection = beginTransaction()) {
            connection.createQuery(
                            """
                                    INSERT INTO stage_templates (id,name,date_entered,date_modified,modified_user_id,created_by,deleted,assigned_user_id,main_template,general_access,chenged_stage_template_list)
                                    VALUES (:idTemplate, :nameTemplate,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,'1','1',0,'1',0,1,0);""")
                    .addParameter("idTemplate", idTemplate)
                    .addParameter("nameTemplate", nameTemplate)
                    .executeUpdate();
            for (int i = 0; i < listStages.size(); i++) {
                connection
                        .createQuery(
                                """
                                        INSERT INTO stage_templates_hrpac_selection_stage_1 (id,date_modified,deleted,stage_templates_id,hrpac_selection_stage_id,sort)
                                        VALUES (gen_random_uuid(),CURRENT_TIMESTAMP,0,:idTemplate,:idStage,:number);""")
                        .addParameter("idTemplate", idTemplate)
                        .addParameter("idStage", listStages.get(i))
                        .addParameter("number", i + 1)
                        .executeUpdate();
            }
            connection.commit();
        }
        return idTemplate;
    }

    public void updateVacancy(VacancyModel vacancy) {
        try (Connection connection = beginTransaction()) {
            connection
                    .createQuery(
                            """
                                    UPDATE hrpac_vacancy SET name=:name,date_entered=:date_entered,date_modified=:date_modified,
                                    modified_user_id=:modified_user_id,created_by=:created_by,description=:description,deleted=:deleted,
                                    assigned_user_id=:assigned_user_id,hrpac_business_units_id_c=:hrpac_business_units_id_c,
                                    hrpac_departments_id_c=:hrpac_departments_id_c,project_id_c=:project_id_c,
                                    hrpac_cities_id_c=:hrpac_cities_id_c,user_id_c=:user_id_c,user_id1_c=:user_id1_c,
                                    user_id2_c=:user_id2_c,hrpac_vacancy_statuses_id_c=:hrpac_vacancy_statuses_id_c,salary_min=:salary_min,
                                    salary_max=:salary_max,currency_id=:currency_id,amount=:amount,stack=:stack,
                                    hrpac_vacancy_names_id_c=:hrpac_vacancy_names_id_c,grade=:grade,reason_for_opening_id=:reason_for_opening_id,
                                    vacansy_url=:vacansy_url,test_url=:test_url,hrpac_vacancy_difficulty_level_id=:hrpac_vacancy_difficulty_level_id,
                                    office_job=:office_job,office_adress=:office_adress,remote_job=:remote_job,job_experience_from=:job_experience_from,
                                    job_experience_to=:job_experience_to,bonuses=:bonuses,frequency=:frequency,external_customer=:external_customer,
                                    demands=:demands,external_customer_contact=:external_customer_contact,line_manager_id=:line_manager_id,
                                    date_status_modified=:date_status_modified,direction_section=:direction_section,
                                    hrpac_vacancy_user_name=:hrpac_vacancy_user_name,total_amount=:total_amount,publication=:publication,template_id=:template_id
                                    WHERE id=:id""")
                    .bind(vacancy)
                    .executeUpdate();
            connection.commit();
        }
    }

    public void deleteVacancy(VacancyModel vacancy) {
        deleteVacancy(vacancy.getId());
    }

    @Step("Удаление вакансии")
    public void deleteVacancy(String vacancyId) {
        deleteVacancy(vacancyId, true);
    }

    @Step("Удаление вакансии")
    public void deleteVacancy(String vacancyId, boolean templateDelete) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_vacancy SET deleted=1 WHERE id=:idVacancy")
                    .addParameter("idVacancy", vacancyId)
                    .executeUpdate();
            if (templateDelete) {
                deleteStageTemplate(sql.getSQLVacancies().getStageTemplateIdOnVacancy(vacancyId));
            }
            connection.commit();
        }
    }

    @Step("Удаление шаблона этапов подбора")
    public void deleteStageTemplate(String templateId) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("update stage_templates set deleted = 1 WHERE id=:idTemplate;")
                    .addParameter("idTemplate", templateId)
                    .executeUpdate();
            connection
                    .createQuery(
                            "update stage_templates_hrpac_selection_stage_1 set deleted = 1 WHERE stage_templates_id=:idTemplate;")
                    .addParameter("idTemplate", templateId)
                    .executeUpdate();
            connection.commit();
        }
    }

    @Step("Удаление шаблона вакансии")
    public void deleteVacancyTemplate(String vacancyTemplateName) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_vacancy_template SET deleted=1 WHERE name=:vacancyTemplateName")
                    .addParameter("vacancyTemplateName", vacancyTemplateName)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Создание записи о публикации вакансии
     */
    public void createPublication(VacancyModel vacancy, String idUser) {
        try (Connection connection = beginTransaction()) {
            connection
                    .createQuery(
                            """
                                    INSERT INTO hrpac_published_vacancy (id,name,date_entered,date_modified,modified_user_id,created_by,description,deleted,
                                    url,specializations,salary_from,salary_to,salary_gross,indicate_address,salary_currency,key_skills,
                                    accept_temporary,employment,experience,schedule,contacts,response_notifications,test_required,billing_type,vacancy_id,
                                    external_id,status,expires_at,area,work_site,get_responds,answer_responds,mass_vacancy,published_at,published_user_id,
                                    superjob_type_of_work,superjob_place_of_work,superjob_payment_period,superjob_moveable,superjob_covid,updated_at)
                                    VALUES (gen_random_uuid(),:name,CURRENT_TIMESTAMP,CURRENT_TIMESTAMP,'1','1','Описание',1,
                                    'hh.ru/vacancy/78768987','5.110','1','1','after_taxes','do_not_indicate_address','RUR','Коммуникабельность',
                                    '0','full','between3And6','fullDay','do_not_show_in_vacancy','0','0','standart',:idVacancy,
                                    '78768987','published','1682851010','1','hh','0','0','0',CURRENT_TIMESTAMP,:idUser,
                                    '6','0','1','1','1',CURRENT_TIMESTAMP);""")
                    .addParameter("name", vacancy.getName())
                    .addParameter("idVacancy", vacancy.getId())
                    .addParameter("idUser", idUser)
                    .executeUpdate();
            connection.commit();
        }
    }

    public enum Grades {
        grade1("grade1", "Грейд 1"),
        grade2("grade2", "Грейд 2"),
        grade3("grade3", "Грейд 3"),
        grade4("grade4", "Грейд 4"),
        grade5("grade5", "Грейд 5"),
        grade6("grade6", "Грейд 6"),
        intern("intern", "Стажёр");

        private final String sqlGrade;
        @Getter
        private final String uiGrade;

        Grades(String sqlGrade, String uiGrade) {
            this.sqlGrade = sqlGrade;
            this.uiGrade = uiGrade;
        }
    }

    @Getter
    public enum VacancyStatus {
        OPEN("Открыта"),
        CANCELED("Отменена"),
        ON_PAUSE("На паузе"),
        CLOSED("Закрыта"),
        RECRUITING_OVER("Подбор окончен"),
        NEW("Новая"),
        VACANCY_LAUNCH("Запуск вакансии"),
        APPROVAL_HR_BP("Согласование HR BP"),
        APPROVAL_MANAGER("Согласование руководителя");

        private final String name;

        VacancyStatus(String name) {
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    @Getter
    public enum VacancyType {
        REGULAR("Обычная (без вложенности)", 4),
        MULTI("Мультивакансия", 3),
        NESTED("Вложенная вакансия", 2);

        private final String name;
        private final Integer dbValue;

        VacancyType(String name, Integer dbValue) {
            this.name = name;
            this.dbValue = dbValue;
        }

        @Override
        public String toString() {
            return dbValue.toString();
        }
    }

}
