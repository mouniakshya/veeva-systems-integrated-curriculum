package com.pharmatrack.automation.bdd;

import com.pharmatrack.automation.config.ConfigReader;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.Assert;

import java.time.LocalDate;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class BatchApprovalSteps {

    private Long batchId;
    private String inspectorUser;
    private String inspectorPass;

    @Before
    public void setup() {
        RestAssured.baseURI = ConfigReader.baseUrl();
    }

    @Given("the quality inspector is logged in")
    public void theQualityInspectorIsLoggedIn() {
        inspectorUser = "inspector";
        inspectorPass = "inspector123";

        given()
                .auth().preemptive().basic(inspectorUser, inspectorPass)
                .when()
                .get("/api/auth/me")
                .then()
                .statusCode(200);

        // Register a fresh pending batch as admin for this scenario
        Long productId = given()
                .auth().preemptive().basic("admin", "admin123")
                .when()
                .get("/api/products")
                .then()
                .statusCode(200)
                .extract().jsonPath().getLong("[0].id");

        String batchNumber = "BCH-BDD-" + (System.nanoTime() % 1_000_000);
        Map<String, Object> batchPayload = Map.of(
                "batchNumber", batchNumber,
                "productId", productId,
                "quantity", 4000,
                "manufacturingDate", LocalDate.now().minusDays(3).toString(),
                "expiryDate", LocalDate.now().plusMonths(12).toString(),
                "facility", "BDD Validation Line"
        );

        batchId = given()
                .auth().preemptive().basic("admin", "admin123")
                .contentType(ContentType.JSON)
                .body(batchPayload)
                .when()
                .post("/api/batches")
                .then()
                .statusCode(201)
                .extract().jsonPath().getLong("id");
    }

    @When("the inspector submits a successful inspection")
    public void theInspectorSubmitsASuccessfulInspection() {
        Map<String, Object> inspection = Map.of(
                "batchId", batchId,
                "result", "PASSED",
                "potencyPass", true,
                "packagingPass", true,
                "visualPass", true,
                "remarks", "Passed all quality checks"
        );

        given()
                .auth().preemptive().basic(inspectorUser, inspectorPass)
                .contentType(ContentType.JSON)
                .body(inspection)
                .when()
                .post("/api/inspections")
                .then()
                .statusCode(201);
    }

    @When("the inspector submits a failed inspection")
    public void theInspectorSubmitsAFailedInspection() {
        Map<String, Object> inspection = Map.of(
                "batchId", batchId,
                "result", "FAILED",
                "potencyPass", false,
                "packagingPass", true,
                "visualPass", true,
                "remarks", "Failed assay specification"
        );

        given()
                .auth().preemptive().basic(inspectorUser, inspectorPass)
                .contentType(ContentType.JSON)
                .body(inspection)
                .when()
                .post("/api/inspections")
                .then()
                .statusCode(201);
    }

    @Then("the batch status should be {word}")
    public void theBatchStatusShouldBe(String expectedStatus) {
        String actualStatus = given()
                .auth().preemptive().basic(inspectorUser, inspectorPass)
                .when()
                .get("/api/batches/{id}", batchId)
                .then()
                .statusCode(200)
                .extract().jsonPath().getString("status");

        Assert.assertEquals(actualStatus, expectedStatus.toUpperCase());
    }

    @And("the rejected batch cannot be approved for distribution")
    public void theRejectedBatchCannotBeApprovedForDistribution() {
        Response res = given()
                .auth().preemptive().basic("admin", "admin123")
                .when()
                .post("/api/batches/{id}/distribute", batchId);

        Assert.assertEquals(res.statusCode(), 400);
        Assert.assertTrue(res.jsonPath().getString("message").contains("Rejected"));
    }
}
