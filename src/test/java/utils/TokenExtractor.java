package utils;

import io.restassured.response.Response;

public class TokenExtractor {
    public static String getAccessToken(Response response) {
        return response.jsonPath().getString("accessToken"); // Возвращает "Bearer ..."
    }
}