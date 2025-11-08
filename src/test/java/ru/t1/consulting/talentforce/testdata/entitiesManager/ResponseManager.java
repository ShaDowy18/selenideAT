package ru.t1.consulting.talentforce.testdata.entitiesManager;

import io.qameta.allure.Step;
import lombok.Getter;
import org.sql2o.Connection;
import ru.t1.consulting.talentforce.db.model.ResponseModel;
import ru.t1.consulting.talentforce.testdata.SQL.SQL;
import ru.t1.consulting.talentforce.testdata.faker.Fio;
import ru.t1.consulting.talentforce.utils.DatabaseConnectionManager;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Класс для управления откликами
 */
public class ResponseManager extends DatabaseConnectionManager {

    /**
     * Создание модели отклика
     */
    public ResponseModel createResponseModel() {
        Fio fio = gtd.getFullNameAutotest();
        SQL.NameId city = sql.getRandomCities();
        String externalId = gtd.generateRowId();
        return ResponseModel.builder()
                .name(fio.getFullName())
                .date_entered(Timestamp.valueOf(LocalDateTime.now().minusHours(3).withNano(0)))
                .date_modified(Timestamp.valueOf(LocalDateTime.now().minusHours(3).withNano(0)))
                .deleted(false)
                .checked(false)
                .check_status("new")
                .last_name(fio.lastName())
                .first_name(fio.firstName())
                .middle_name(fio.middleName())
                .birth_date(Date.valueOf(LocalDate.now().minusYears(gtd.getRandomAge())))
                .email("testEmail@nota.tech")
                .phone(gtd.getFullPhoneNumber())
                .external_id(externalId)
                .messages("Меня заинтересовала вакансия QA-инженера в вашей компании, и я хотел бы предложить свою кандидатуру на эту позицию.\n" +
                        "\n" +
                        "За последние 3 года я успешно работал в сфере обеспечения качества программного обеспечения, где приобрел обширный опыт в тестировании веб-приложений и мобильных платформ. " +
                        "В своей практике я применял как ручное, так и автоматизированное тестирование, что позволило мне развить комплексный подход к обеспечению качества продукта")
                .currency_id("-99")
                .city(city.getName())
                .owner_user_id("1")
                .build();
    }

    /**
     * Создание нового отклика
     */
    public ResponseModel createNewResponse(String responseAuthorId, String vacancyId, String workSite, String candidateInfo, String source) {
        String idResponse = gtd.generateRowId();
        ResponseModel response = createResponseModel();
        response.setId(idResponse);
        response.setModified_user_id(responseAuthorId);
        response.setCreated_by(responseAuthorId);
        response.setVacancy_id(vacancyId);
        response.setVacancy_job_type(workSite);
        response.setCandidate_data_field(candidateInfo);
        response.setWork_site(workSite);
        response.setHrpac_sources_id(source);
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            INSERT INTO hrpac_candidate_responds (id, name, date_entered, date_modified, modified_user_id,
                            created_by, deleted, checked, check_status,
                            vacancy_id, vacancy_job_type, last_name, first_name, middle_name, birth_date, email, phone,
                            candidate_data_field, external_id, messages, currency_id, work_site, city, owner_user_id, hrpac_sources_id) 
                            VALUES (:id, :name, :date_entered, :date_modified, :modified_user_id, :created_by, :deleted, :checked, :check_status,
                            :vacancy_id, :vacancy_job_type, :last_name, :first_name, :middle_name, :birth_date, :email, :phone,
                            :candidate_data_field, :external_id, :messages, :currency_id, :work_site, :city, :owner_user_id, :hrpac_sources_id)""")
                    .bind(response)
                    .executeUpdate();
            connection.commit();
        }
        System.out.println("ID сгенерированного отклика: " + response.getId());
        return sql.getRespondById(response.getId());
    }

    /**
     * Удаление отклика
     */
    public void deleteResponse(ResponseModel response) {
        deleteResponse(response.getId());
    }

    @Step("Удаление отклика")
    public void deleteResponse(String idResponse) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("UPDATE hrpac_candidate_responds SET deleted=1 WHERE id=:idResponse;")
                    .addParameter("idResponse", idResponse)
                    .executeUpdate();
            connection.commit();
        }
    }

    /**
     * Изменение статуса отклика
     */
    public void setResponseStatus(String idResponse, ResponseStatus responseStatus) {
        try (Connection connection = beginTransaction()) {
            connection.createQuery("""
                            UPDATE hrpac_candidate_responds SET check_status=:responseStatus WHERE id=:idResponse;""")
                    .addParameter("idResponse", idResponse)
                    .addParameter("responseStatus", responseStatus.getValue())
                    .executeUpdate();
            connection.commit();
        }
    }

    public static String getCandidateDataFromJson(String fileName) {
            try (InputStream inputStream = ResponseManager.class.getClassLoader()
                    .getResourceAsStream("testdata/candidateDataFromResume/" + fileName)) {
                assert inputStream != null;
                return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
            }
         catch (IOException e) {
            throw new RuntimeException("JSON-файл не найден: testdata/candidateDataFromResume/" + fileName, e);
        }
    }


    @Getter
    public enum Source {
        HH("aec4494c-ca97-0e38-cc4e-5da47707c35d", "HH.ru", "hh"),
        AVITO("856b80b9-49f6-d462-1d6d-60d439efd04c", "Avito", "avito"),
        SUPERJOB("46db05ef-8e39-7906-36bf-6030e3f6b6c3", "Superjob", "superjob"),
        RABOTARU("e59722e2-1ed9-352c-76de-607dfcecacaa", "Работа.ру", "rabotaru"),
        API("23356921-03eb-ac13-c032-65d4a591100c", "API", "api"),
        SELF_RESPONSE("", "На финальной проверке", "self_response"),
        CAREER_PAGE("6fd8b944-add7-45d1-a37a-60623a5c1160", "Карьерная страница", "career_page"),
        REFERAL("53959eb5-1ead-4214-a93b-bcf3b6ae1858", "Реферальная программа", "referal");

        final String id;
        final String name;
        final String value;

        Source(String id, String name, String value) {
            this.id = id;
            this.name = name;
            this.value = value;
        }
    }

    @Getter
    public enum ResponseStatus {
        ADDED("added"),
        REJECTION("rejected"),
        NEW("new");

        final String value;

        ResponseStatus(String value) {
            this.value = value;
        }
    }
}
