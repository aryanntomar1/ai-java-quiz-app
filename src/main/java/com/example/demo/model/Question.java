package com.example.demo.model;

public class Question {

    private int qno;
    private String question;
    private boolean answer;
    private boolean userans;
    private int marks;

    public boolean isUserans() {
		return userans;
	}

	public void setUserans(boolean userans) {
		this.userans = userans;
	}

	public int getMarks() {
		return marks;
	}

	public void setMarks(int marks) {
		this.marks = marks;
	}

	public Question() {
    }

    public int getQno() {
        return qno;
    }

    public void setQno(int qno) {
        this.qno = qno;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public boolean isAnswer() {
        return answer;
    }

    public void setAnswer(boolean answer) {
        this.answer = answer;
    }
}