package ru.t1.consulting.talentforce.api.schema.comments;

import ru.t1.consulting.talentforce.api.endpoint.Path;
import ru.t1.consulting.talentforce.api.endpoint.standart.ApiV8Module;
import ru.t1.consulting.talentforce.api.schema.data.CreateRequest;
import ru.t1.consulting.talentforce.api.schema.data.DataItem;
import ru.t1.consulting.talentforce.db.model.UserModel;

public class CommentAttributesGenerator {

    public DataItem<CommentAttributesRespModel> generateAttributes(UserModel user, String text, Path.Modules parentType, String parentId) {
        return new ApiV8Module().createItem(user, CommentAttributesRespModel.class,
                CreateRequest.builder()
                        .data(DataItem.builder()
                                .type(Path.Modules.HRPAC_COMMENTS)
                                .attributes(
                                        CommentAttributesReqModel.builder()
                                                .text(text)
                                                .parentType(parentType.toString())
                                                .parentId(parentId)
                                                .build()).build())
                        .build());
    }
}
