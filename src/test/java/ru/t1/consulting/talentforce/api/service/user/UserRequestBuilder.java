package ru.t1.consulting.talentforce.api.service.user;

import ru.t1.consulting.talentforce.api.schema.user.UserAttributesReqModel;

import static ru.t1.consulting.talentforce.TFProject.gtd;

public class UserRequestBuilder {

    public static UserAttributesReqModel createDefaultUserRequest(String userName) {
        String firstName = gtd.getRandomFirstName();
        String lastName = gtd.getRandomLastName();
        String email = "test_T" + gtd.getValue1XX() + "@yahoo.com";

        return UserAttributesReqModel.builder()
                .userName(userName)
                .systemGeneratedPassword(true)
                .firstName(firstName)
                .lastName(lastName)
                .fullName(firstName + " " + lastName)
                .name(firstName + " " + lastName)
                .isAdmin(false)
                .externalAuthOnly(false)
                .status("Active")
                .email1(email)
                .build();
    }

    public static UserAttributesReqModel createAdminUserRequest(String userName) {
        UserAttributesReqModel request = createDefaultUserRequest(userName);
        return UserAttributesReqModel.builder()
                .userName(userName)
                .systemGeneratedPassword(request.getSystemGeneratedPassword())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .fullName(request.getFullName())
                .name(request.getName())
                .isAdmin(true)
                .externalAuthOnly(false)
                .status("Active")
                .email1(request.getEmail1())
                .build();
    }
}