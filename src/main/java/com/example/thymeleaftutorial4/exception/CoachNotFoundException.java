package com.example.thymeleaftutorial4.exception;

public class CoachNotFoundException extends RuntimeException{
    public CoachNotFoundException(String message){
        super(message);
    }
}
