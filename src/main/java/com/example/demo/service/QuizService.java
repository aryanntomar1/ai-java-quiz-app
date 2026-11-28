package com.example.demo.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.example.demo.model.Question;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
@Service
public class QuizService {
	private static final Logger log = LoggerFactory.getLogger(QuizService.class);
	private static final int max_attempts = 3;
	private static final String PROMPT = """
			Output only a valid JSON array. 
			Return ONLY a valid JSON array.
			Do not include any conversational text, Mark down formatting, intro, outro
			Do not include markdown
			Do not use ```json.
			Do not explain anything.
			Do not add extra text.
			Generate 5 random java true/false declarative statement.
			
				The JSON array itself MUST be ordered by qno.

				The first object must have qno = 1,
				the second qno = 2,
				the third qno = 3,
				the fourth qno = 4,
				the fifth qno = 5.
				Never shuffle the objects.
			CRITICAL: Do not generate question starting with "what", "why", "how", "which","or", "is". Every item must be a fact based statement.
				
				Each JSON object must have exactly these three keys:
				1. "qno"(Integer:sequential no. 1 to 5)
				2. "question"(the statement String)
				3. "answer"(boolean:true/false)
				
				Strict format example:
				[
				{
				"qno": 1,
				"question": "An interface can contain private methods since Java 9.",
				"answer": true
				}
				]
				
			do not miss last bracket of json format	
		
			
			""";
	private final ChatClient chatClient;
	private final ObjectMapper mapper = new ObjectMapper();
	
	
	public QuizService(ChatClient.Builder chatClient) {
		super();
		this.chatClient = chatClient.build();
	}
	public List<Question>  generateQuestions()
			{
		for(int attempt = 1; attempt <= max_attempts; attempt++)
		{
			try {
				String raw = chatClient.prompt(PROMPT).call().content();
				String json = extractJsonArray(raw);
				List<Question> list = mapper.readValue(json, new TypeReference<List<Question>>() {});

                if (list.size() == 5) {
                    return list;
                }
                log.warn("Attempt {}: expected 5 questions but got {}", attempt, list.size());
			}
			catch(Exception e) {
				log.warn("Attempt {} failed: {}", attempt, e.getMessage());
				
			}
		}
		throw new IllegalStateException("could not generate a valid quiz after" + max_attempts +"attempts");
			}
	private String extractJsonArray(String raw) {
        int start = raw.indexOf('[');
        int end = raw.lastIndexOf(']');
        if (start == -1 || end == -1 || end < start) {
            throw new IllegalArgumentException("No JSON array found in model response");
        }
        return raw.substring(start, end + 1);
	
	}
}
