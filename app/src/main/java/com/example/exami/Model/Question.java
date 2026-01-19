package com.example.exami.Model;

public class Question {
    private int id;
    private String questionText;
    private String option1, option2, option3, option4;
    private String correctAnswer;
    private int categoryId;
    private String imagePath; // ✅ New field for image

    public Question(int id, String questionText, String option1, String option2, String option3,
                    String option4, String correctAnswer, int categoryId, String imagePath) {
        this.id = id;
        this.questionText = questionText;
        this.option1 = option1;
        this.option2 = option2;
        this.option3 = option3;
        this.option4 = option4;
        this.correctAnswer = correctAnswer;
        this.categoryId = categoryId;
        this.imagePath = imagePath;
    }

    // Getters
    public int getId() { return id; }
    public String getQuestionText() { return questionText; }
    public String getOption1() { return option1; }
    public String getOption2() { return option2; }
    public String getOption3() { return option3; }
    public String getOption4() { return option4; }
    public String getCorrectAnswer() { return correctAnswer; }
    public int getCategoryId() { return categoryId; }
    public String getImagePath() { return imagePath; }

    public String getCategoryName() {
        return null; // You can customize this if needed
    }
}
