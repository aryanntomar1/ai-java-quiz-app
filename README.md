# AI-Powered Java Quiz Application

A web app that uses an LLM to generate Java true/false quiz questions on the fly.

## Tech Stack
Java | Spring Boot | Spring AI | ChatClient | Spring MVC | Jackson | Thymeleaf

## Features
- Generates 5 Java true/false questions dynamically using Spring AI
- Prompt designed to return structured JSON, mapped to Java objects with Jackson ObjectMapper
- Session-based question navigation using HttpSession, Spring MVC and Thymeleaf views

## How It Works
Prompt -> LLM (via ChatClient) -> JSON response -> Jackson -> List of Question objects -> stored in HttpSession -> shown one by one with Thymeleaf

## How to Run
1. Install Ollama (https://ollama.com) and start it
2. Download the model: `ollama pull llama3.2:3b`
3. The model is configured in `src/main/resources/application.properties`: `spring.ai.ollama.chat.options.model=llama3.2:3b`
4. Run the app: `./mvnw spring-boot:run`
5. Open http://localhost:8080
