package ru.t1.consulting.talentforce.api.service.user;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8Module;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleModuleName;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleNameId;
import ru.t1.consulting.talentforce.api.schema.ErrorModel;
import ru.t1.consulting.talentforce.api.schema.data.CreateRequest;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.schema.user.UserAttributesReqModel;
import ru.t1.consulting.talentforce.api.schema.user.UserAttributesRespModel;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.util.Map;

import static ru.t1.consulting.talentforce.api.endpoint.Path.Modules.Users;

public class UserApiManager {
    private final Path.Modules module = Users;

    @Step("Создание пользователя")
    public DataItem<UserAttributesRespModel> createUser(UserModel user, UserAttributesReqModel request) {
        return new ApiV8Module().createItem(user, UserAttributesRespModel.class,
                CreateRequest.builder()
                        .data(DataItem.builder()
                                .type(module)
                                .attributes(request).build())
                        .build());
    }

    @Step("Получение пользователя")
    public DataItem<UserAttributesRespModel> getUser(UserModel user, String idUser) {
        return new ApiV8ModuleNameId(module).getItem(user, UserAttributesRespModel.class, idUser);
    }

    @Step("Получение пользователя с ошибкой")
    public DataItem<ErrorModel> getUserError(UserModel user, String idUser) {
        return new ApiV8ModuleNameId(module).getItem(user, ErrorModel.class, idUser);
    }

    @Step("Получение списка пользователей")
    public Map<String, UserAttributesRespModel> getUsers(UserModel user, Map<String, Object> queryParams) {
        return new ApiV8ModuleModuleName(module).getItems(user, UserAttributesRespModel.class, queryParams);
    }

    @Step("Удаление пользователя")
    public void deleteUser(UserModel user, String idUser) {
        new ApiV8ModuleNameId(module).deleteItem(user, idUser);
    }
}
