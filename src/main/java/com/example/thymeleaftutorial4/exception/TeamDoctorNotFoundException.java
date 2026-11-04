package com.example.thymeleaftutorial4.exception;

public class TeamDoctorNotFoundException extends RuntimeException{
    public TeamDoctorNotFoundException(String message){
        super(message);
    }
}
