package com.hapifyme.api.utils;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import static org.awaitility.Awaitility.await;
import static java.util.concurrent.TimeUnit.SECONDS;

public class ApiPoller {

    public static String waitForConfirmationToken(String apiKey, String email) {

        final String[] tokenHolder = new String[1];

        await()
                .atMost(30, SECONDS)
                .pollInterval(3, SECONDS)
                .until(() -> {
                    Response response = RestAssured
                            .given()
                            .header("Authorization", apiKey)
                            .queryParam("username_or_email", email)
                            .get("/user/retrieve_token.php");

                    if (response.getStatusCode() == 200 && response.jsonPath().getString("confirmation_token") != null) {
                        tokenHolder[0] = response.jsonPath().getString("confirmation_token");
                        return true;
                    }
                    return false;
                });

        return tokenHolder[0];
    }
}
