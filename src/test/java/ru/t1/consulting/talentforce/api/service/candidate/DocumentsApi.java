package ru.t1.consulting.talentforce.api.service.candidate;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.apache.poi.ss.formula.functions.T;
import ru.t1.consulting.talentforce.api.Service;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleNameId;
import ru.t1.consulting.talentforce.api.schema.candidate.DocumentsModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.io.File;
import java.util.List;
import java.util.Map;

public class DocumentsApi {

    /**
     * @param user       - пользователь
     * @param id         - ID записи
     * @param file       - путь до файла
     * @param moduleName - модуль записи
     * @return - ответ о вложении файла
     */
    @Step("Добавление документа кандидату")
    public DataItem<T> addDocument(UserModel user, String id, String file, Path.Modules moduleName) {
        Map<String, String> formParams = Map.of(
                "id", id,
                "moduleName", moduleName.name());
        return new Service().sendApiRequest(
                user,
                "/Api/V8/addDocument",
                "POST",
                null,
                formParams,
                "file", new File(file),
                200
        );
    }

    /**
     * @param user      - пользователь
     * @param vacancyId - ID вакансии
     * @param file      - путь до файла
     * @return - ответ о вложении файла
     */
    @Step("Отправить отклик к вакансии в виде файла")
    public DataItem<T> addRespondFromDocument(UserModel user, String vacancyId, String file) {
        Map<String, String> formParams = Map.of("id", vacancyId);
        return new Service().sendApiRequest(
                user,
                "/Api/V8/addCandidateRespondFromDocument",
                "POST",
                null,
                formParams,
                "resume_file", new File(file),
                200
        );
    }

    /**
     * @param user      - пользователь
     * @param file      - путь до файла
     * @return - ответ о вложении файла
     */
    @Step("Отправить отклик к вакансии в виде файла")
    public DataItem<T> addCandidateFromDocument(UserModel user, String file) {
        return new Service().sendApiRequest(
                user,
                "/Api/V8/addCandidateFromDocument",
                "POST",
                null,
                null,
                "resume_file", new File(file),
                200
        );
    }

    /**
     * @param user - пользователь
     * @param id   - ID записи
     * @return - ответ о вложении файла
     */
    @Step("Открепление кандидата от вакансии")
    public Response getDocument(UserModel user, String id) {
        return new ApiV8ModuleNameId("/Api/V8/getDocument").getRawItem(user, id);
    }

    /**
     * @param user - пользователь
     * @param id   - ID записи
     * @return - ответ о вложении файла
     */
    @Step("Открепление кандидата от вакансии")
    public List<DocumentsModel> getDocuments(UserModel user, Path.Modules moduleName, String id) {
        return new ApiV8ModuleNameId("/Api/V8/getDocuments" + moduleName.name()).getItems(user, id, DocumentsModel.class);
    }

    /**
     * @param user - пользователь
     * @param id   - ID записи
     */
    @Step("Открепление кандидата от вакансии")
    public void deleteDocuments(UserModel user, String id) {
        new ApiV8ModuleNameId("/Api/V8/deleteDocument").deleteItem(user, id);
    }
}
