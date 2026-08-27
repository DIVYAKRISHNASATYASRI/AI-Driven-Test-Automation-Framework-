package com.aitest.tests.api;

import com.aitest.api.ApiClient;
import com.aitest.base.BaseApiTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

/**
 * API regression — ReqRes users endpoints via REST Assured wrapper.
 */
public class UserApiTest extends BaseApiTest {

    private ApiClient api;

    @BeforeClass(alwaysRun = true)
    public void init() {
        api = new ApiClient();
    }

    @Test(description = "GET /users returns paginated list", groups = {"smoke", "api"})
    public void getUsers_shouldReturnData() {
        step("GET /users?page=1");
        Response response = api.get("/users", Map.of("page", 1));

        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertTrue(response.jsonPath().getList("data").size() > 0, "data list should not be empty");
        Assert.assertNotNull(response.jsonPath().getString("data[0].email"));
    }

    @Test(description = "GET /users/{id} returns a single user", groups = {"api"})
    public void getUserById_shouldReturnUser() {
        step("GET /users/2");
        Response response = api.get("/users/2");

        Assert.assertEquals(response.statusCode(), 200);
        Assert.assertEquals(response.jsonPath().getInt("data.id"), 2);
        Assert.assertTrue(response.jsonPath().getString("data.email").contains("@"));
    }

    @Test(description = "POST /users creates a user resource", groups = {"smoke", "api"})
    public void createUser_shouldReturnCreated() {
        step("POST /users with name and job");
        Map<String, String> body = new HashMap<>();
        body.put("name", "Interview Demo");
        body.put("job", "QA Automation");

        Response response = api.post("/users", body);

        Assert.assertEquals(response.statusCode(), 201);
        Assert.assertEquals(response.jsonPath().getString("name"), "Interview Demo");
        Assert.assertNotNull(response.jsonPath().getString("id"));
        Assert.assertNotNull(response.jsonPath().getString("createdAt"));
    }

    @Test(description = "GET unknown user returns 404", groups = {"api"})
    public void getUnknownUser_shouldReturn404() {
        step("GET /users/23 (ReqRes known 404)");
        Response response = api.get("/users/23");
        Assert.assertEquals(response.statusCode(), 404);
    }
}
