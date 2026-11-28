package com.example.demo.controller;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.model.Question;

import jakarta.servlet.http.HttpSession;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Controller
public class HomeController {
private final ChatClient chatClient;

public HomeController(ChatClient.Builder chatClient) {
	this.chatClient = chatClient.build();
}

@GetMapping("/")
public String show (ModelMap model, HttpSession session)throws Exception {
	String s1 = """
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
	
	String s2 = chatClient.prompt(s1).call().content();
	System.out.println(s2);
	ObjectMapper mapper = new ObjectMapper();
	List<Question> list = mapper.readValue(s2,new TypeReference<List<Question>>(){});
	session.setAttribute("list", list);
	session.setAttribute("count",0);
	
	model.addAttribute("current_question",list.get(0));
	return "question";
}


@GetMapping("/next")
public String nextQuestion(HttpSession session, ModelMap model,@RequestParam("userans")boolean userans) {
	
	List<Question> list = (List<Question>)session.getAttribute("list");
	int count =(int) session.getAttribute("count");
	list.get(count).setUserans(userans);
	if(userans == list.get(count).isAnswer())
	{
		list.get(count).setMarks(1);
	}
	System.out.println("userans=>  "+userans+"\t Correct ans =>  "+list.get(count).isAnswer()); 
	session.setAttribute("count", ++count);
	if(count == 5) {
		int c = 0;
		for(Question q: list)
		{
			c = c + q.getMarks();
		}
		model.addAttribute("total",c);
		return "result";
	}
	
	model.addAttribute("current_question",list.get(count));
	
    return "question";
	
   
}
}
