package ru.t1.consulting.talentforce.api.service.requests;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8Module;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleModuleName;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleNameId;
import ru.t1.consulting.talentforce.api.schema.ErrorModel;
import ru.t1.consulting.talentforce.api.schema.coordinationReq.CoordinationAttributesReqModel;
import ru.t1.consulting.talentforce.api.schema.coordinationReq.CoordinationAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.data.CreateRequest;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.util.Map;

import static ru.t1.consulting.talentforce.api.endpoint.Path.Modules.HRPAC_COORDINATION_REQUESTS;

public class RequestsApiManager extends Path {
    private final Modules module = HRPAC_COORDINATION_REQUESTS;

    @Step("Создание заявки")
    public DataItem<CoordinationAttributesRespModel> createRequest(UserModel user, CoordinationAttributesReqModel request) {
        return new ApiV8Module().createItem(user, CoordinationAttributesRespModel.class,
                CreateRequest.builder()
                        .data(DataItem.builder()
                                .type(module)
                                .attributes(request).build())
                        .build());
    }

    @Step("Получение заявки")
    public DataItem<CoordinationAttributesRespModel> getRequest(UserModel user, String requestId) {
        return new ApiV8ModuleNameId(module).getItem(user, CoordinationAttributesRespModel.class, requestId);
    }

    @Step("Получение заявки с ошибкой")
    public DataItem<ErrorModel> getRequestError(UserModel user, String requestId) {
        return new ApiV8ModuleNameId(module).getItem(user, ErrorModel.class, requestId);
    }

    @Step("Получение списка заявок")
    public Map<String, CoordinationAttributesRespModel> getRequests(UserModel user, Map<String, Object> queryParams) {
        return new ApiV8ModuleModuleName(module).getItems(user, CoordinationAttributesRespModel.class, queryParams);
    }

    @Step("Удаление заявки")
    public void deleteRequest(UserModel user, String idUser) {
        new ApiV8ModuleNameId(module).deleteItem(user, idUser);
    }
}
