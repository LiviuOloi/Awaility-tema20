package com.hapifyme.api.tests;

import com.hapifyme.api.models.*;
import com.hapifyme.api.utils.ApiPoller;
import com.hapifyme.api.utils.DataGenerator;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class UserLifecycleTest {

    private CreateUserResponse userResponse;
    private UserLoginRequest loginRequest;
    private User currentUser;
    private UserLoginResponse loginResponse;

    @BeforeClass
    public void setup() {


        loginResponse = new UserLoginResponse();
        currentUser = new User();
        userResponse = new CreateUserResponse();
        loginRequest = new UserLoginRequest();
        currentUser.email = DataGenerator.randomEmail();
        currentUser.password = DataGenerator.randomPassword();
        currentUser.first_name = DataGenerator.randomFirstName();
        currentUser.last_name = DataGenerator.randomLastName();
        RestAssured.baseURI = "https://test.hapifyme.com/api";
    }

    // 1. CREATE USER
    @Test(priority = 1)
    public void createUser() {

        UserRegisterRequest request = new UserRegisterRequest();
        request.email = currentUser.email;
        request.password = currentUser.password;
        request.first_name = currentUser.first_name;
        request.last_name = currentUser.last_name;

        Response response = given()
                .contentType("application/json")
                .body(request)
                .post("/user/register.php");

        response.then().statusCode(201);

        userResponse = response.as(CreateUserResponse.class);


        Assert.assertNotNull(userResponse.apiKey, "api_key should not be null");
        Assert.assertNotNull(userResponse.username, "username should not be null");
        currentUser.username = userResponse.username;
        currentUser.user_id = userResponse.user_id;

    }

    // 2. RETRIEVE CONFIRMATION TOKEN (ASYNC)
    @Test(priority = 2)
    public void retrieveConfirmationToken() {

        var confirmationToken = ApiPoller.waitForConfirmationToken(userResponse.apiKey, userResponse.username);

        Assert.assertNotNull(confirmationToken, "Confirmation token should not be null");
        currentUser.confirmation_token = confirmationToken;


    }

    // 3. CONFIRM ACCOUNT
    @Test(priority = 3)
    public void confirmAccount() {

        Response response = given()
                .queryParam("token", currentUser.confirmation_token)
                .get("/user/confirm_email.php");

        response.then().statusCode(200);


    }

    // 4. LOGIN USER
    @Test(priority = 4)
    public void loginUser() {


        loginRequest.username = currentUser.username;
        loginRequest.password = currentUser.password;

        Response response = given()
                .contentType("application/json")
                .body(loginRequest)
                .post("/user/login.php");

        response.then().statusCode(200);

        loginResponse = response.as(UserLoginResponse.class);

        Assert.assertNotNull(loginResponse.token, "Bearer token should not be null");


    }

    // 5. READ & VALIDATE PROFILE
    @Test(priority = 5)
    public void getProfile() {

        Response response = given()
                .header("Authorization", userResponse.apiKey)
                .queryParam("user_id", currentUser.user_id)
                .get("/user/get_profile.php");

        response.then().statusCode(200);

        String returnedEmail = response.jsonPath().getString("user.email");
        String returnedFirstname = response.jsonPath().getString("user.first_name");
        String returnedLastname = response.jsonPath().getString("user.last_name");
        String fullName = returnedFirstname + " " + returnedLastname;
        Assert.assertEquals(returnedEmail, currentUser.email, "Email should match registered email");
        Assert.assertEquals(fullName, currentUser.getFullName(), "Username should match the registered user");
    }

    // 6. UPDATE PROFILE
    @Test(priority = 6)
    public void updateProfile() {

        String newFirstName = "QA";

        String body = "{ \"first_name\": \"" + newFirstName + "\", \"last_name\": \"" + currentUser.last_name + "\" }";

        Response response = given()
                .header("Authorization", userResponse.apiKey)
                .contentType("application/json")
                .body(body)
                .put("/user/update_profile.php");

        response.then().statusCode(200);
    }

    // 7. DELETE PROFILE AND NEGATIVE CHECK
    @Test(priority = 7)
    public void deleteProfile() {

        Response response = given()
                .header("Authorization", "Bearer " + loginResponse.token)
                .delete("/user/delete_profile.php");

        response.then().statusCode(200);

        Response responseProfile = given()
                .header("Authorization", userResponse.apiKey)
                .queryParam("user_id", currentUser.user_id)
                .get("/user/get_profile.php");

        Assert.assertTrue(
                responseProfile.getStatusCode() == 200
                        && responseProfile.jsonPath().getString("message").equals("User not found."),
                "Expected user not found after deletion"
        );
    }
}
