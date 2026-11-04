package com.example.thymeleaftutorial4.exception;

public class TeamManagerNotFoundException extends RuntimeException{
    public TeamManagerNotFoundException(String message){
        super(message);
    }
}
