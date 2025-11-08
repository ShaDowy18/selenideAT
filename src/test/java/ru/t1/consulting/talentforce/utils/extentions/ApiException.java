package ru.t1.consulting.talentforce.utils.extentions;

import lombok.Getter;
import ru.t1.consulting.talentforce.api.schema.ErrorModel;

@Getter
public class ApiException extends RuntimeException {
    private final int statusCode;
    private final ErrorModel errorModel;

    public ApiException(int statusCode, ErrorModel errorModel) {
        super("API error, status code: " + statusCode + ", message: " + errorModel.getDetail());
        this.statusCode = statusCode;
        this.errorModel = errorModel;
    }
}

