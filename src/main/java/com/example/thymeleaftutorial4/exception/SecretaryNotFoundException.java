package com.example.thymeleaftutorial4.exception;

public class SecretaryNotFoundException extends RuntimeException{
    public SecretaryNotFoundException(String message){
        super(message);
    }
}
