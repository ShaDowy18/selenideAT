package ru.t1.consulting.talentforce.api.service.directories;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.api.endpoint.Path.Modules;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8Module;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleModuleName;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8ModuleNameId;
import ru.t1.consulting.talentforce.api.schema.data.CreateRequest;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.api.schema.directory.DirectoryAttributesReqModel;
import ru.t1.consulting.talentforce.api.schema.directory.DirectoryAttributesRespModel;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.util.Map;

public class DirectoryApiManager {

    @Step("Создание записи в справочнике")
    public DataItem<DirectoryAttributesRespModel> createEntry(UserModel user, Modules module) {
        return new ApiV8Module().createItem(user, DirectoryAttributesRespModel.class,
                CreateRequest.builder()
                        .data(DataItem.builder()
                                .type(module)
                                .attributes(DirectoryAttributesReqModel.builder()
                                        .build()).build())
                        .build());
    }

    @Step("Получение вакансии с id = {idVacancy}")
    public DataItem<DirectoryAttributesRespModel> getEntry(UserModel user, Modules module, String idVacancy) {
        return new ApiV8ModuleNameId(module).getItem(user, DirectoryAttributesRespModel.class, idVacancy);
    }

    @Step("Получение списка вакансий")
    public Map<String, DirectoryAttributesRespModel> getEntries(UserModel user, Modules module, Map<String, Object> queryParams) {
        return new ApiV8ModuleModuleName(module).getItems(user, DirectoryAttributesRespModel.class, queryParams);
    }

    @Step("Удаление вакансии с id = {idEntry}")
    public void deleteEntry(UserModel user, Modules module, String idEntry) {
        new ApiV8ModuleNameId(module).deleteItem(user, idEntry);
    }
}
