package ru.t1.consulting.talentforce.api.service.comments;

import io.qameta.allure.Step;
import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.schema.comments.CommentAttributesGenerator;
import ru.t1.consulting.talentforce.api.schema.comments.CommentAttributesRespModel;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.db.model.UserModel;

public class CommentsApiManager {

    @Step("Создание комментария")
    public DataItem<CommentAttributesRespModel> createComment(UserModel user, String text, Path.Modules parentType, String parentId) {
        return new CommentAttributesGenerator().generateAttributes(user, text, parentType, parentId);
    }


}
