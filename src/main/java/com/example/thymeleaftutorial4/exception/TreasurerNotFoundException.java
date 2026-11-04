package com.example.thymeleaftutorial4.exception;

public class TreasurerNotFoundException extends RuntimeException{
    public TreasurerNotFoundException(String message){
        super(message);
    }
}
