import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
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
public class TaskRunner implements CommandLineRunner {

    @Value("${app.user.name}")
    private String name;

    @Value("${app.user.regNo}")
    private String regNo;

    @Value("${app.user.email}")
    private String email;

    @Autowired
    private RestTemplate restTemplate;

    @Override
    public void run(String... args) throws Exception {

        System.out.println("Starting application flow...");

        // --- Step 1: Send a POST request to generate a webhook ---
        String generateWebhookUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", name);
        requestBody.put("regNo", regNo);
        requestBody.put("email", email);

        ResponseEntity<Map> responseEntity = restTemplate.postForEntity(generateWebhookUrl, requestBody, Map.class);
        Map<String, String> responseBody = responseEntity.getBody();

        String webhookUrl = responseBody.get("webhookUrl");
        String accessToken = responseBody.get("accessToken");

        System.out.println("Webhook generated. Webhook URL: " + webhookUrl);
        System.out.println("Access Token received: " + accessToken);

        // --- Step 2: Determine the SQL question based on the registration number ---
        String lastTwoDigitsStr = regNo.substring(regNo.length() - 2);
        int lastTwoDigits = Integer.parseInt(lastTwoDigitsStr);
        String finalQuery;

        if (lastTwoDigits % 2 != 0) {
            // RegNo is odd, solve Question 1.
            System.out.println("RegNo is odd. Solving Question 1.");
            // Replace this with your actual SQL query for Question 1.
            finalQuery = "SELECT\n" +
                    "  T1.AMOUNT AS SALARY,\n" +
                    "  CONCAT(T2.FIRST_NAME, ' ', T2.LAST_NAME) AS NAME,\n" +
                    "  (YEAR(CURDATE()) - YEAR(T2.DOB)) AS AGE,\n" +
                    "  T3.DEPARTMENT_NAME\n" +
                    "FROM PAYMENTS AS T1\n" +
                    "JOIN EMPLOYEE AS T2\n" +
                    "  ON T1.EMP_ID = T2.EMP_ID\n" +
                    "JOIN DEPARTMENT AS T3\n" +
                    "  ON T2.DEPARTMENT = T3.DEPARTMENT_ID\n" +
                    "WHERE\n" +
                    "  DAY(T1.PAYMENT_TIME) != 1\n" +
                    "ORDER BY\n" +
                    "  SALARY DESC\n" +
                    "LIMIT 1;";
        } else {
            // RegNo is even, solve Question 2.
            System.out.println("RegNo is even. Solving Question 2.");
            // Replace this with your actual SQL query for Question 2.
            finalQuery = "YOUR_SQL_QUERY_FOR_QUESTION_2_HERE";
        }

        System.out.println("Final query determined: " + finalQuery);

        // --- Step 3: Send the solution to the webhook URL using JWT ---
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", "Bearer " + accessToken);
        headers.setContentType(MediaType.APPLICATION_JSON);

        Map<String, String> solutionBody = new HashMap<>();
        solutionBody.put("finalQuery", finalQuery);

        HttpEntity<Map<String, String>> request = new HttpEntity<>(solutionBody, headers);

        System.out.println("Submitting solution to webhook...");
        ResponseEntity<String> submissionResponse = restTemplate.postForEntity(webhookUrl, request, String.class);

        System.out.println("Submission successful. Server response: " + submissionResponse.getBody());
    }
}