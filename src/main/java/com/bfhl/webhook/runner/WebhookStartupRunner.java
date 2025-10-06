package com.bfhl.webhook.runner;

import com.bfhl.webhook.dto.WebhookRequest;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.boot.CommandLineRunner;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Component
public class WebhookStartupRunner implements CommandLineRunner {

    private static final String GENERATE_WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

    private static final String SUBMIT_WEBHOOK_URL =
            "https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA";

    @Override
    public void run(String... args) throws Exception {
        System.out.println("=== Starting Webhook Challenge ===");

        // Step 1: Generate webhook
        RestTemplate restTemplate = new RestTemplate();

        // TODO: Replace with your actual details
        WebhookRequest request = new WebhookRequest(
                "Naman Goyal",           // ⚠️ REPLACE: Your name
                "112215120",          // ⚠️ REPLACE: Your registration number (EVEN)
                "namanmaheshgoyal@gmail.com"   // ⚠️ REPLACE: Your email
        );

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<WebhookRequest> entity = new HttpEntity<>(request, headers);

        System.out.println("Step 1: Generating webhook...");
        ResponseEntity<JsonNode> response = restTemplate.postForEntity(
                GENERATE_WEBHOOK_URL,
                entity,
                JsonNode.class
        );

        if (response.getBody() == null) {
            System.err.println("Failed to generate webhook");
            return;
        }

        String webhookUrl = response.getBody().get("webhook").asText();
        String accessToken = response.getBody().get("accessToken").asText();

        System.out.println("Webhook URL: " + webhookUrl);
        System.out.println("Access Token received");

        // Step 2: Determine question based on regNo
        String regNo = request.getRegNo();
        int lastTwoDigits = Integer.parseInt(regNo.substring(regNo.length() - 2));
        boolean isOdd = lastTwoDigits % 2 != 0;

        System.out.println("Last two digits: " + lastTwoDigits);
        System.out.println("Question type: " + (isOdd ? "ODD (Question 1)" : "EVEN (Question 2)"));

        // Step 3: Get SQL solution based on question type
        String sqlQuery = getSqlSolution(isOdd);

        System.out.println("\nStep 2: Submitting solution...");
        System.out.println("SQL Query: " + sqlQuery);

        // Step 4: Submit solution
        HttpHeaders submitHeaders = new HttpHeaders();
        submitHeaders.setContentType(MediaType.APPLICATION_JSON);
        submitHeaders.set("Authorization", accessToken);

        Map<String, String> solutionBody = new HashMap<>();
        solutionBody.put("finalQuery", sqlQuery);

        HttpEntity<Map<String, String>> submitEntity =
                new HttpEntity<>(solutionBody, submitHeaders);

        ResponseEntity<String> submitResponse = restTemplate.postForEntity(
                SUBMIT_WEBHOOK_URL,
                submitEntity,
                String.class
        );

        System.out.println("\n=== Submission Response ===");
        System.out.println("Status Code: " + submitResponse.getStatusCode());
        System.out.println("Response: " + submitResponse.getBody());
        System.out.println("=== Challenge Complete ===");
    }

    private String getSqlSolution(boolean isOdd) {
        if (isOdd) {
            // Question 1 Solution (ODD regNo)
            return "SELECT * FROM table_name WHERE condition";
        } else {
            // Question 2 Solution (EVEN regNo) - YOUR SQL QUERY IS HERE! ✅
            return "SELECT E1.EMP_ID, E1.FIRST_NAME, E1.LAST_NAME, D.DEPARTMENT_NAME, COUNT(E2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT FROM EMPLOYEE E1 JOIN DEPARTMENT D ON E1.DEPARTMENT = D.DEPARTMENT_ID LEFT JOIN EMPLOYEE E2 ON E1.DEPARTMENT = E2.DEPARTMENT AND E2.DOB > E1.DOB GROUP BY E1.EMP_ID, E1.FIRST_NAME, E1.LAST_NAME, D.DEPARTMENT_NAME ORDER BY E1.EMP_ID DESC";
        }
    }
}