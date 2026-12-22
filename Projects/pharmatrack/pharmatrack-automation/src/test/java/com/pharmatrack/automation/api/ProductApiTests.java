package com.pharmatrack.automation.api;

import com.pharmatrack.automation.config.ConfigReader;
import com.pharmatrack.automation.listeners.TestExecutionListener;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Listeners(TestExecutionListener.class)
public class ProductApiTests {

    private Long createdProductId;
    private String productCode;

    @BeforeClass(alwaysRun = true)
    public void configureRestAssured() {
        RestAssured.baseURI = ConfigReader.baseUrl();
        productCode = "MED-API-" + (System.currentTimeMillis() % 100000);
    }

    @Test(groups = {"smoke", "api"}, priority = 1, description = "POST /api/products creates a new medicine")
    public void createMedicineApi() {
        Map<String, Object> body = Map.of(
                "productCode", productCode,
                "name", "Omeprazole Delayed Release",
                "category", "Gastrointestinal",
                "dosageForm", "Capsule",
                "strength", "20 mg",
                "manufacturer", "MediCore Labs",
                "storageCondition", "15-25°C Dry Place"
        );

        Response response = given()
                .auth().preemptive().basic("admin", "admin123")
                .contentType(ContentType.JSON)
                .body(body)
                .when()
                .post("/api/products")
                .then()
                .statusCode(201)
                .body("productCode", equalTo(productCode))
                .body("name", equalTo("Omeprazole Delayed Release"))
                .body("strength", equalTo("20 mg"))
                .body("id", notNullValue())
                .extract().response();

        createdProductId = response.jsonPath().getLong("id");
        Assert.assertNotNull(createdProductId);
    }

    @Test(groups = {"smoke", "api"}, priority = 2, dependsOnMethods = "createMedicineApi",
            description = "GET /api/products/{id} retrieves created medicine details")
    public void getMedicineByIdApi() {
        given()
                .auth().preemptive().basic("admin", "admin123")
                .when()
                .get("/api/products/{id}", createdProductId)
                .then()
                .statusCode(200)
                .body("id", equalTo(createdProductId.intValue()))
                .body("productCode", equalTo(productCode))
                .body("category", equalTo("Gastrointestinal"));
    }

    @Test(groups = {"regression", "api"}, priority = 3, dependsOnMethods = "getMedicineByIdApi",
            description = "PUT /api/products/{id} updates medicine information")
    public void updateMedicineApi() {
        Map<String, Object> updated = Map.of(
                "productCode", productCode,
                "name", "Omeprazole EC Forte",
                "category", "Gastrointestinal",
                "dosageForm", "Capsule",
                "strength", "40 mg",
                "manufacturer", "MediCore Labs",
                "storageCondition", "Below 25°C"
        );

        given()
                .auth().preemptive().basic("admin", "admin123")
                .contentType(ContentType.JSON)
                .body(updated)
                .when()
                .put("/api/products/{id}", createdProductId)
                .then()
                .statusCode(200)
                .body("name", equalTo("Omeprazole EC Forte"))
                .body("strength", equalTo("40 mg"))
                .body("storageCondition", equalTo("Below 25°C"));
    }

    @Test(groups = {"regression", "api"}, priority = 4, dependsOnMethods = "updateMedicineApi",
            description = "DELETE /api/products/{id} deletes medicine and returns 404 afterwards")
    public void deleteMedicineApi() {
        given()
                .auth().preemptive().basic("admin", "admin123")
                .when()
                .delete("/api/products/{id}", createdProductId)
                .then()
                .statusCode(200)
                .body("message", containsString("deleted"));

        given()
                .auth().preemptive().basic("admin", "admin123")
                .when()
                .get("/api/products/{id}", createdProductId)
                .then()
                .statusCode(404);
    }

    @Test(groups = {"regression", "api"}, description = "Verify role-based access control and unauthenticated rejection")
    public void verifyApiRoleBasedAccessControl() {
        given()
                .when()
                .get("/api/products")
                .then()
                .statusCode(401);

        Map<String, Object> payload = Map.of(
                "productCode", "MED-RBAC-99",
                "name", "Restricted Medicine",
                "category", "Analgesic",
                "dosageForm", "Tablet",
                "strength", "100 mg",
                "manufacturer", "LabX",
                "storageCondition", "15-25°C"
        );

        given()
                .auth().preemptive().basic("inspector", "inspector123")
                .contentType(ContentType.JSON)
                .body(payload)
                .when()
                .post("/api/products")
                .then()
                .statusCode(403)
                .body("message", containsString("Access denied"));
    }
}
