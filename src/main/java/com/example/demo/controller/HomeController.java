package com.example.demo.controller;

import java.util.List;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.model.Question;
import com.example.demo.service.QuizService;

import jakarta.servlet.http.HttpSession;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Controller
public class HomeController {

	private final QuizService quizService;
	
public HomeController(QuizService quizService) {
		super();
		this.quizService = quizService;
	}


@GetMapping("/")
public String show (ModelMap model, HttpSession session)throws Exception {
	try {
	List<Question> list = quizService.generateQuestions();
	session.setAttribute("list", list);
	session.setAttribute("count",0);
	session.setAttribute("score",0);
	
	model.addAttribute("current_question",list.get(0));
	return "question";
	}
	catch(Exception e)
	{
		model.addAttribute("error","could not generate quiz. Please try again");
		return "error";
	}
}


@GetMapping("/next")
public String nextQuestion(HttpSession session, ModelMap model,@RequestParam("userans")boolean userans) {
	
	List<Question> list = (List<Question>)session.getAttribute("list");
	Integer count =(Integer) session.getAttribute("count");
	Integer score =(Integer) session.getAttribute("score");
	
	if(list == null || count == null || score == null) {
		return "redirect:/";
	}
	
	if(userans == list.get(count).isAnswer())
	{
		score++;
	}
	count++;
	//System.out.println("userans=>  "+userans+"\t Correct ans =>  "+list.get(count).isAnswer()); 
	session.setAttribute("score", score);
	session.setAttribute("count", count);
	
	if(count >= list.size()) {
		
		model.addAttribute("score", score);
		model.addAttribute("total", list.size());
		return "result";
	}
	
	model.addAttribute("current_question",list.get(count));
	
    return "question";
	
   
}
}
