package ru.t1.consulting.talentforce.api.service.offer;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8BinaryOffer;
import ru.t1.consulting.talentforce.db.model.UserModel;

public class OfferApiManager {

    @Step("Получение оффера у кандидата {candidateId} на вакансии {vacancyId}")
    public String getOffer(UserModel user, String vacancyId, String candidateId) {
        return new ApiV8BinaryOffer().getItem(user, vacancyId, candidateId);
    }
}
