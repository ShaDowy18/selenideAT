package ru.t1.consulting.talentforce.api.service.vacancy;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8Module;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleModuleName;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleNameId;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleNameIds;
import ru.t1.consulting.talentforce.api.schema.data.CreateRequest;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.schema.stages.PossibleStagesRespModel;
import ru.t1.consulting.talentforce.api.schema.stages.StageAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyAttributesReqModel;
import ru.t1.consulting.talentforce.api.schema.vacancy.VacancyAttributesRespModel;
import ru.t1.consulting.talentforce.db.model.UserModel;
import ru.t1.consulting.talentforce.db.model.VacancyModel;

import java.util.Map;

import static ru.t1.consulting.talentforce.TFProject.vacancyManager;
import static ru.t1.consulting.talentforce.api.endpoint.Path.Modules.*;
import static ru.t1.consulting.talentforce.testdata.entitiesManager.VacancyManager.VacancyStatus.OPEN;

public class VacancyApiManager extends Path {
    private final Modules module = HRPAC_VACANCY;

    @Step("Создание вакансии")
    public DataItem<VacancyAttributesRespModel> createVacancy(UserModel user, VacancyAttributesReqModel request) {
        return new ApiV8Module().createItem(user, VacancyAttributesRespModel.class,
                CreateRequest.builder()
                        .data(DataItem.builder()
                                .type(module)
                                .attributes(request).build())
                        .build());
    }

    @Step("Создание вакансии в статусе \"Открыта\"")
    public String createOpenVacancy(UserModel user, VacancyModel vacancyModel) {
        DataItem<VacancyAttributesRespModel> vacancy =
                createVacancy(user, VacancyRequestBuilder.createFullVacancyRequest(vacancyModel));
        vacancyManager.updateVacancyStatusById(OPEN.getName(), vacancy.getId());

        return vacancy.getId();
    }

    @Step("Обновление вакансии с id = {vacancyId}")
    public void updateVacancy(UserModel user, VacancyAttributesReqModel request, String vacancyId) {
        new ApiV8Module().updateItem(user, VacancyAttributesRespModel.class,
                CreateRequest.builder()
                        .data(DataItem.builder()
                                .type(module)
                                .id(vacancyId)
                                .attributes(request).build())
                        .build());
    }

    @Step("Получение вакансии с id = {idVacancy}")
    public DataItem<VacancyAttributesRespModel> getVacancy(UserModel user, String idVacancy) {
        return new ApiV8ModuleNameId(module).getItem(user, VacancyAttributesRespModel.class, idVacancy);
    }

    @Step("Получение списка вакансий")
    public Map<String, VacancyAttributesRespModel> getVacancies(UserModel user, Map<String, Object> queryParams) {
        return new ApiV8ModuleModuleName(module).getItems(user, VacancyAttributesRespModel.class, queryParams);
    }

    @Step("Удаление вакансии с id = {idVacancy}")
    public void deleteVacancy(UserModel user, String idVacancy) {
        new ApiV8ModuleNameId(module).deleteItem(user, idVacancy);
    }

    @Step("Получение списка этапов'")
    public Map<String, StageAttributesRespModel> getStages(UserModel user, Map<String, Object> queryParams) {
        return new ApiV8ModuleModuleName(HRPAC_SELECTION_STAGE).getItems(user, StageAttributesRespModel.class, queryParams);
    }


    @Step("Получение списка доступных для перевода этапов")
    public Map<String, PossibleStagesRespModel> getPossibleStages(UserModel user, String candidateId, String vacancyId) {
        return new ApiV8ModuleNameIds(possibleSelectionStage).getItems(user, PossibleStagesRespModel.class, vacancyId, candidateId);
    }
}
