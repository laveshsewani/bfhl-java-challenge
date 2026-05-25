package com.bfhl.hiring.service;

import com.bfhl.hiring.dto.QueryRequest;
import com.bfhl.hiring.dto.RegistrationRequest;
import com.bfhl.hiring.dto.RegistrationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
@Slf4j
@RequiredArgsConstructor
public class HiringService {

    private final WebClient webClient;

    @Value("${bfhl.hiring.url}")
    private String generateWebhookUrl;

    @Value("${bfhl.hiring.name}")
    private String name;

    @Value("${bfhl.hiring.regNo}")
    private String regNo;

    @Value("${bfhl.hiring.email}")
    private String email;

    /**
     * Finds highest salary credited to an employee for transactions NOT made on the 1st day of any month.
     */
    private static final String SQL_QUERY = "SELECT " +
            "p.AMOUNT AS SALARY, " +
            "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
            "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
            "d.DEPARTMENT_NAME " +
            "FROM PAYMENTS p " +
            "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
            "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
            "WHERE DAY(p.PAYMENT_TIME) <> 1 " +
            "ORDER BY p.AMOUNT DESC " +
            "LIMIT 1;";

    public void processChallenge() {
        log.info("Starting BFHL Java Challenge Execution...");

        RegistrationRequest request = new RegistrationRequest(name, regNo, email);
        log.debug("Sending POST request to generate webhook: {}", generateWebhookUrl);

        try {
            RegistrationResponse response = webClient.post()
                    .uri(generateWebhookUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(RegistrationResponse.class)
                    .block();

            if (response == null || response.getWebhookUrl() == null || response.getAccessToken() == null) {
                log.error("Failed to retrieve a valid response from generating webhook");
                return;
            }

            log.info("Received Webhook URL: {}", response.getWebhookUrl());
            log.info("Received Access Token: [PROTECTED]");

            submitQuery(response.getWebhookUrl(), response.getAccessToken());

        } catch (Exception e) {
            log.error("An error occurred during the webhook generation process", e);
        }
    }

    private void submitQuery(String webhookUrl, String accessToken) {
        log.info("Submitting SQL query to Webhook...");
        QueryRequest queryRequest = new QueryRequest(SQL_QUERY);

        try {
            String result = webClient.post()
                    .uri(webhookUrl)
                    .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(queryRequest)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("Successfully submitted query. Response from server: {}", result);
        } catch (Exception e) {
            log.error("An error occurred while submitting the query to the webhook", e);
        }
    }
}
