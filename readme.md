# Software Testing Automation Tool

![Status](https://img.shields.io/badge/status-course%20project-yellow)
![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-backend-6DB33F?logo=springboot&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-build-C71A36?logo=apachemaven&logoColor=white)

An agentic, AI-assisted software testing system built around the **Model Context Protocol (MCP)**. A testing agent autonomously generates, runs, and refines tests against coverage feedback, applied here to an LLM-enabled Spring Boot chatbot.

This is Minh Nguyen's (**MN_team**) final project for **DePaul University — SE 333, Spring 2026**.

---

## Table of Contents

- [About](#about)
- [Components](#components)
- [Tech Stack](#tech-stack)
- [API Documentation](#api-documentation)
- [Getting Started](#getting-started)
- [Testing & Coverage](#testing--coverage)
- [Branch Structure](#branch-structure)
- [Repository Contents](#repository-contents)
- [Troubleshooting](#troubleshooting)
- [Course Context & Acknowledgments](#course-context--acknowledgments)
- [License](#license)

## About

This project explores agentic, AI-assisted software engineering: instead of writing tests by hand, an MCP-based agent generates test cases, executes them, reads back coverage results, and iterates until it closes the gaps — while also handling Git operations (branching, commits, pull requests) for every change it makes.

That agent is then pointed at a real target: an LLM-enabled chatbot built in Spring Boot, extended from the course's starter project. This pairs two open questions — *"can an agent test conventional code well?"* and *"how do you even test the LLM-driven parts of a system?"* — inside one project.

## Components

**1. MCP Testing Agent**
- An MCP server (Python, built with [FastMCP](https://github.com/jlowin/fastmcp)) exposed over SSE and connected to VS Code's Chat/MCP tooling
- Agent behavior, tool permissions, and instructions are defined in `.github/prompts/tester.prompt.md`
- Runs an iterative loop: generate tests → execute → parse JaCoCo coverage → target the remaining gaps → regenerate → repeat
- Uses the [GitHub MCP server](https://github.com/github/github-mcp-server) to automate a trunk-based Git workflow (feature branch → commit → pull request → merge)

**2. LLM-Enabled Chatbot (Spring Boot)**
- Extends DePaul SE 333's [`llm-enabled-se`](https://github.com/SE333DePaul/llm-enabled-se) starter chatbot
- Exposes a chat endpoint and a text-summarization endpoint (see [API Documentation](#api-documentation))
- Persists data locally with an embedded H2 database
- Packaged for containerized deployment with Docker

## Tech Stack

- **Application language:** Java 25
- **Agent language:** Python (via [`uv`](https://github.com/astral-sh/uv))
- **Framework:** Spring Boot
- **Build tool:** Maven (via the `mvnw` wrapper)
- **Testing:** JUnit 5, Mockito
- **Coverage:** JaCoCo
- **Database:** H2 (embedded)
- **Containerization:** Docker
- **Agent tooling:** Model Context Protocol (MCP), FastMCP, VS Code Chat, GitHub MCP server

## API Documentation

| Endpoint | Method | Purpose | Request payload | Response |
|---|---|---|---|---|
| `/api/chat` | `POST` | Primary LLM chat interface; keeps track of session context | User message + session ID | Agent reply + token usage |
| `/api/review/summarize` | `POST` | Condenses long text via the review service | Raw text + target length | Summary text + key extracted topics |

## Getting Started

### Prerequisites
- Java 25 (JDK)
- [Docker Desktop](https://www.docker.com/products/docker-desktop/)
- Maven (or the bundled `mvnw` wrapper — no local Maven install required)
- An LLM API key for the chatbot's `.env` file

### Local Setup

```bash
# 1. Clone the repo and switch to the branch with the full implementation
#    (see Branch Structure below — currently `sprint3`)
git clone https://github.com/minhnguyen3001/Software_Testing_Automation_Tool.git
cd Software_Testing_Automation_Tool
git checkout sprint3

# 2. Create a .env file in the project root with your LLM API key(s)

# 3. Make the Maven wrapper executable
chmod +x mvnw

# 4. Install dependencies and run the baseline test suite
./mvnw clean install

# 5. Start the application
./mvnw spring-boot:run
```

The chatbot will be available at `http://localhost:8080`.

### Docker Deployment

```bash
docker build -t llm-chatbot-agent .
docker run -p 8080:8080 --env-file .env llm-chatbot-agent
```

## Testing & Coverage

- Unit and integration tests run on **JUnit 5** and **Mockito**
- **JaCoCo** generates a coverage report at `target/site/jacoco/jacoco.xml` after a test run
- The MCP testing agent parses that report to find uncovered lines/branches and writes new tests to close them

```bash
./mvnw test
```

## Branch Structure

> **Heads up:** `main` currently holds project documentation (this README, the sprint notes, and the final presentation) rather than the application source.

Per the course's sprint workflow, implementation work lives on dedicated branches:

- `sprint1` — MCP server and testing-agent foundations
- `sprint2` — LLM-enabled chatbot extension
- `sprint3` — the final, most complete version of both the agent and the chatbot

**Check out `sprint3` for the buildable, runnable project.** It may be worth merging that work into `main` once the course concludes, so newcomers land on working code by default.

## Repository Contents

- `readme.md` — this file
- `sprint3.md` — Sprint 3 deliverables: API docs, setup guide, and troubleshooting notes
- `img/` — setup-walkthrough screenshots (MCP server, VS Code integration, GitHub MCP tools)
- `Minh_Nguyen_Finnal_Project_Presentation.pptx` — final project presentation slides _(filename has a small typo — "Finnal" → "Final" — worth a rename)_

## Troubleshooting

- **Build fails with "unsupported class file major version":** a local JDK version mismatch. Confirm your JDK is set to Java 25 and that `pom.xml`'s `maven-compiler-plugin` targets Java 25.
- **Git won't switch branches or merge, citing `.metals/metals.lock.db`:** the VS Code Scala/Java (Metals) extension has it locked. Delete the file, retry the branch switch, and add `.metals/` to `.gitignore` so it isn't tracked again.
- **Git keeps flagging local database changes:** the app's embedded H2 database writes a `chatbot-db.mv.db` file locally. Discard it with `git checkout -- data/chatbot-db.mv.db` and add `data/*.db` to `.gitignore`.

## Course Context & Acknowledgments

- Final project for **DePaul University — SE 333, Spring 2026**
- Team: **MN_team** (Minh Nguyen)
- Chatbot base: [`SE333DePaul/llm-enabled-se`](https://github.com/SE333DePaul/llm-enabled-se)
- Built on the [Model Context Protocol](https://modelcontextprotocol.io/), [FastMCP](https://github.com/jlowin/fastmcp), and the [GitHub MCP server](https://github.com/github/github-mcp-server)

## License

No license is currently specified for this repository — all rights are reserved by default. If you'd like others to be able to reuse or contribute to this code, consider adding a license (e.g. MIT or BSD-3-Clause).

---

Maintained by [@minhnguyen3001](https://github.com/minhnguyen3001)
