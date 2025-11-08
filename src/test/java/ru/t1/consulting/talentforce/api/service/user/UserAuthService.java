package ru.t1.consulting.talentforce.api.service.user;

import io.restassured.http.Cookies;
import io.restassured.http.Header;
import io.restassured.response.ExtractableResponse;
import io.restassured.response.Response;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.t1.consulting.talentforce.api.auth.AccessToken;
import ru.t1.consulting.talentforce.api.endpoint.lk.LkkEndpoint;
import ru.t1.consulting.talentforce.api.schema.token.TokenResponseModel;
import ru.t1.consulting.talentforce.api.service.Login;
import ru.t1.consulting.talentforce.db.model.UserModel;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class UserAuthService {
    private static final Map<String, UserAuthData> userAuthCache = new ConcurrentHashMap<>();

    public UserAuthService() {
    }

    public Cookies getAuthCookie(UserModel user) {
        UserAuthData authData = getUserAuthData(user);
        if (authData.getCookies() == null) {
            updateAuth(user);
        }
        return authData.getCookies();
    }

    public void clearCookie(UserModel user) {
        UserAuthData authData = getUserAuthData(user);
        authData.setCookies(null);
    }

    public void clearCookie() {
        userAuthCache.clear();
    }

    public String getLkkSessionId(UserModel user) {
        UserAuthData authData = getUserAuthData(user);
        if (authData.getSessionId() == null) {
            updateLkkAuth(user);
        }
        return authData.getSessionId();
    }

    public Header getApiSessionCookie(UserModel user) {
        UserAuthData authData = getUserAuthData(user);
        if (authData.getAccessToken() == null) {
            updateToken(user);
        }
        return new Header("Authorization", "Bearer " + authData.getAccessToken());
    }

    public Cookies getLkkCookie(UserModel user) {
        UserAuthData authData = getUserAuthData(user);
        if (authData.getCookies() == null) {
            updateLkkAuth(user);
        }
        return authData.getCookies();
    }

    private void updateToken(UserModel user) {
        TokenResponseModel token = new AccessToken().getToken(user);
        UserAuthData authData = getUserAuthData(user);
        authData.setRefreshToken(token.getRefreshToken());
        authData.setAccessToken(token.getAccessToken());
    }

    private void updateAuth(UserModel user) {
        ExtractableResponse<Response> auth = new Login().auth(user);
        UserAuthData authData = getUserAuthData(user);
        authData.setCookies(auth.response().getDetailedCookies());
    }


    private void updateLkkAuth(UserModel user) {
        ExtractableResponse<Response> auth = new LkkEndpoint().auth(user);
        UserAuthData authData = getUserAuthData(user);
        authData.setCookies(auth.response().getDetailedCookies());
        authData.setSessionId(auth.body()
                .jsonPath()
                .getString("data.session_id"));
    }

    private UserAuthData getUserAuthData(UserModel user) {
        return userAuthCache.computeIfAbsent(user.getId(), k -> new UserAuthData());
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    private static class UserAuthData {
        private String refreshToken;
        private String accessToken;
        private String sessionId;
        private Cookies cookies;
    }
}
