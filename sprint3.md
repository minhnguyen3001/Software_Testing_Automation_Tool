## Sprint 3: Final Deliverables & Documentation

### Project Iteration and Auditability
This project demonstrates continuous iteration driven by automated testing and coverage metrics. Our development lifecycle follows a strict cycle:
* Feature implementation and Model Context Protocol (MCP) tool design.
* Unit and integration testing using JUnit 5 and Mockito.
* Test execution and coverage analysis via JaCoCo.
* Refactoring and metrics improvement based on test failures and coverage gaps.
All progression cycles, including test-driven fixes and CI/CD workflow runs, are fully auditable within the commit history of the `sprint3` branch on GitHub.

### Complete MCP Tool API Documentation

**1. Chat Controller Endpoint**
* **Path:** `POST /api/chat`
* **Description:** Primary interface for LLM interaction. Accepts user queries and maintains session context.
* **Payload:** JSON object containing `ChatRequest` (user message, session ID).
* **Response:** JSON object containing `ChatResponse` (agent reply, token usage).

**2. Review & Summarization Endpoint**
* **Path:** `POST /api/review/summarize`
* **Description:** Analyzes and condenses large text inputs using the `ReviewService`.
* **Payload:** JSON object containing `SummarizeRequest` (raw text, target length).
* **Response:** JSON object containing `ReviewResponse` (summarized text, key extracted topics).

### Installation and Configuration Guide

**Prerequisites:**
* Java 25 installed locally.
* Docker Desktop installed and running.
* Maven installed (or utilize the provided `mvnw` wrapper).

**Local Setup:**
1. Clone the repository and checkout the active branch.
2. Create a `.env` file in the root directory and add your LLM API keys.
3. Run `chmod +x mvnw` to make the Maven wrapper executable.
4. Execute `./mvnw clean install` to resolve dependencies and run baseline tests.
5. Start the Spring Boot application using `./mvnw spring-boot:run`.

**Docker Deployment:**
1. Build the Docker image using `docker build -t llm-chatbot-agent .`
2. Run the container and map the ports using `docker run -p 8080:8080 --env-file .env llm-chatbot-agent`

### Troubleshooting and FAQ

**Q: My build fails with "unsupported class file major version" errors.**
**A:** This indicates a Java version mismatch. Ensure your local JDK is set to Java 25 and that the `pom.xml` explicitly targets Java 25 in the `maven-compiler-plugin` properties.

**Q: Git refuses to switch branches or merge due to `.metals/metals.lock.db` being overwritten.**
**A:** The VS Code Scala/Java extension actively locks this file. Delete the file using `rm -rf .metals/metals.lock.db` and immediately switch branches. Ensure `.metals/` is added to your `.gitignore` to prevent future tracking.

**Q: Git is tracking my local database changes and blocking my commits.**
**A:** The application uses an embedded H2 database that generates a `chatbot-db.mv.db` file locally. Run `git checkout -- data/chatbot-db.mv.db` to discard the local tracking, and ensure `data/*.db` is listed in your `.gitignore`.
