package com.example.exami.Model;

public class QuestionStatus {
    private int questionNumber;
    private String status;

    public QuestionStatus(int questionNumber, String status) {
        this.questionNumber = questionNumber;
        this.status = status;
    }

    public int getQuestionNumber() {
        return questionNumber;
    }

    public String getStatus() {
        return status;
    }
}
