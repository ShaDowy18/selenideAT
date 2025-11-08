package ru.t1.consulting.talentforce.tests.api;

import io.qameta.allure.AllureId;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import org.apache.poi.ss.formula.functions.T;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.schema.candidate.DocumentsModel;
import ru.t1.consulting.talentforce.api.schema.candidate.response.CandidateAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyAttributesReqModel;
import ru.t1.consulting.talentforce.api.service.vacancy.VacancyRequestBuilder;
import ru.t1.consulting.talentforce.tests.api.candidates.CandidateApiTestBase;
import ru.t1.consulting.talentforce.utils.annotation.Api;
import ru.t1.consulting.talentforce.utils.extentions.ApiException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static ru.t1.consulting.talentforce.TFProject.sql;
import static ru.t1.consulting.talentforce.TFProject.vacancyManager;

@Api
@Epic("Кандидаты")
@Feature("Карточка кандидата")
@DisplayName("Операции с документами")
public class DocumentsApiTest extends CandidateApiTestBase {
    private String documentId;

    @BeforeEach
    public void createTD() {
        candidateId = candidateApiManager.createCandidate(user, candidate).getId();
        vacancy = vacancyManager.createVacancyModel(sql.getUniqueNumber() + 1);
        vacancy.setAmount(1);
        VacancyAttributesReqModel vacancyRequest = VacancyRequestBuilder.createFullVacancyRequest(vacancy);
        vacancyId = vacancyApiManager.createVacancy(user, vacancyRequest).getId();
    }

    @AfterEach
    public void cleanUp() {
        vacancyApiManager.deleteVacancy(user, vacancyId);
    }

    @Test
    @AllureId("53485")
    @DisplayName("Проверка добавления файла к кандидату")
    void checkAddingDocument() {
        candidateId = candidateApiManager.createCandidate(user, candidate).getId();
        DataItem<T> message = documentsApiManager.addDocument(user, candidateId, "src/test/resources/file/resumes/Petrova.doc", Path.Modules.HRPAC_CANDIDATES);
        assertThat(message.getMessage()).isNotNull();
        assertThat(message.getMessage()).isEqualTo("Файл Petrova.doc успешно сохранён");
    }

    @Test
    @AllureId("53428")
    @DisplayName("Проверка получения списка файлов у кандидата")
    void checkListDocuments() {
        addDocument();
        List<DocumentsModel> documentsList = documentsApiManager.getDocuments(user, Path.Modules.HRPAC_CANDIDATES, candidateId);
        assertThat(documentsList.get(0).getId()).isEqualTo(documentId);
        assertThat(documentsList.get(0).getFilename()).isEqualTo("Petrova.doc");
        assertThat(documentsList.get(0).getFileExt()).isEqualTo("doc");
    }

    @Test
    @AllureId("53459")
    @DisplayName("Проверка получения файла у кандидата")
    void checkRawDocument() {
        addDocument();
        Response response = documentsApiManager.getDocument(user, documentId);
        String body = response.getBody().asString();
        assertThat(response.getContentType().equals("application/octet-stream")).isTrue();
        assertThat(body.contains("themeManager.xml")).isTrue();
    }

    @Test
    @AllureId("53431")
    @DisplayName("Проверка удаления файла у кандидата")
    void deleteDocument() {
        addDocument();
        documentsApiManager.deleteDocuments(user, documentId);
        assertThat(sql.getSQLCandidates().getDeleteFieldCandidateDocuments(candidateId)).isEqualTo(true);
    }

    @Test
    @AllureId("53486")
    @DisplayName("Проверка удаления несуществующего файла")
    void deleteNotExistDocument() {
        addDocument();
        ApiException ex = assertThrows(ApiException.class, () ->
                documentsApiManager.deleteDocuments(user, candidateId)
        );
        assertThat(ex.getErrorModel().getDetail()).isNotNull();
        assertThat(ex.getErrorModel().getDetail()).contains("Document with this id was not found");
    }

    @Test
    @AllureId("53494")
    @DisplayName("Проверка добавления недопустимого файла к кандидату")
    void checkSBAddingDocument() {
        ApiException ex = assertThrows(ApiException.class, () ->
                documentsApiManager.addDocument(user, candidateId, "src/test/resources/file/MichaelScott.png", Path.Modules.HRPAC_CANDIDATES)
        );
        assertThat(ex.getStatusCode()).isEqualTo(400);
        assertThat(ex.getMessage()).contains("Файл ''MichaelScott.png'' недопустим по соображениям безопасности");
    }

    @Test
    @AllureId("53456")
    @DisplayName("Проверка добавления отклика из файла к вакансии")
    void checkAddingRespondFromDoc() {
        DataItem<T> message = documentsApiManager.addRespondFromDocument(user, vacancyId, "src/test/resources/file/resumes/Petrova.doc");
        assertThat(message.getMessage()).isNotNull();
        assertThat(message.getMessage()).isEqualTo("Файл Petrova.doc успешно сохранён в карточке отклика");
        documentId = message.getMapInData().get("respondId");
        assertThat(sql.getRespondById(documentId).getVacancy_id()).isEqualTo(vacancyId);
        sql.deleteRespond(documentId);
    }

    @Test
    @AllureId("53472")
    @DisplayName("Проверка добавления кандидата из файла резюме")
    void checkAddingCandidateFromDoc() {
        DataItem<T> message = documentsApiManager.addCandidateFromDocument(user, "src/test/resources/file/resumes/Petrova.doc");
        assertThat(message.getMessage()).isNotNull();
        assertThat(message.getMessage()).isEqualTo("Файл Petrova.doc успешно сохранён");
        candidateId = message.getMapInData().get("candidateId");
        DataItem<CandidateAttributesRespModel> retrievedCandidate = candidateApiManager.getCandidate(user, candidateId);
        assertThat(retrievedCandidate.getAttributes()).isNotNull();
        assertThat(retrievedCandidate.getAttributes().getFirstName()).isEqualTo("Елена");
        assertThat(retrievedCandidate.getAttributes().getLastName()).isEqualTo("Петрова");
        assertThat(retrievedCandidate.getAttributes().getMiddleName()).isEqualTo("Николаевна");
        assertThat(sql.getSQLCandidates().getDeleteFieldCandidateDocuments(candidateId)).isEqualTo(false);
    }

    private void addDocument() {
        documentId = documentsApiManager.addDocument(user, candidateId, "src/test/resources/file/resumes/Petrova.doc", Path.Modules.HRPAC_CANDIDATES).getMapInData().get("documentId");
    }
}
