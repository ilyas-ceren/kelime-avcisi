package com.ceren.ilyas.model;

public class WordData {
    private String word;
    private String category;

    public WordData() {
    }

    public WordData(String word, String category) {
        this.word = word;
        this.category = category;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}

