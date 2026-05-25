# BFHL Java Hiring Challenge

## Project Overview
This is a Spring Boot application created for the Bajaj Finserv Health (BFHL) hiring challenge.
Upon startup, it automatically hits the BFHL webhook generation endpoint using the provided candidate details, retrieves a webhook URL and access token, and then submits a pre-defined SQL query solving the given problem to the generated webhook.

The SQL query solves the problem: Find the highest salary credited to an employee ONLY for transactions NOT made on the 1st day of any month.

## Tech Stack
* Java 17
* Spring Boot 3 (WebFlux / WebClient)
* Maven
* Lombok
* Docker

## Folder Structure
```
.
├── pom.xml                 # Maven build configuration
├── src                     # Source code
│   └── main
│       ├── java/com/bfhl/hiring  # Application code (DTOs, Service, Runner)
│       └── resources             # Application properties
├── postman                 # Postman collection
├── deliverables            # Built JAR file
├── Dockerfile              # Dockerfile for containerization
└── render.yaml             # Render Blueprint configuration
```

## Build Steps
1. Ensure you have Java 17 and Maven installed.
2. Clone the repository.
3. Run `mvn clean package` to build the executable JAR.
4. The JAR will be generated in `target/` and we will place it in `deliverables/app.jar`.

## Run Steps
* Run locally via Maven:
  ```bash
  mvn spring-boot:run
  ```
* Run via JAR:
  ```bash
  java -jar deliverables/app.jar
  ```
* Once the application starts, it will automatically trigger the API flow and log the results to the console. It will also bind to port `8080` (or the `$PORT` environment variable) to stay alive for cloud deployment platforms like Render.

## API Flow Explanation
1. `StartupRunner.java` implements `CommandLineRunner` to trigger the execution on startup.
2. `HiringService.java` sends a `POST` request to `https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA` with candidate details.
3. It extracts `webhookUrl` and `accessToken` from the response.
4. It prepares the SQL query and submits it via a second `POST` request to `webhookUrl`, using `Authorization: Bearer <accessToken>`.

## Postman Usage
You can find the Postman collection inside the `postman/` directory: `BFHL_Challenge.postman_collection.json`.
1. Open Postman.
2. Click **Import**.
3. Select the JSON file.
4. The collection contains the Generate Webhook request and the Submit Query request with environment variables pre-configured.

## Deployment Link
* **Backend (Render):** https://dashboard.render.com
* **Why Render?** Netlify only supports static site hosting and serverless functions (which have execution time limits and require specific handlers). Since this is a standard Spring Boot application that runs on startup and requires a long-running JVM process, Render (or Railway) is the perfect fit for backend container deployment. Netlify is excellent for deploying this documentation/README page if needed.

## Final SQL Query
```sql
SELECT
p.AMOUNT AS SALARY,
CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME,
TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE,
d.DEPARTMENT_NAME
FROM PAYMENTS p
JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID
JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID
WHERE DAY(p.PAYMENT_TIME) <> 1
ORDER BY p.AMOUNT DESC
LIMIT 1;
```

## Screenshots
![Startup Log Execution](screenshot1.png)
![Postman Output](screenshot2.png)
