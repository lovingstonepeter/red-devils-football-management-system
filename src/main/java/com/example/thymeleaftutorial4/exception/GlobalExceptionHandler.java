package com.example.thymeleaftutorial4.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {

    // PLAYER NOT FOUND
    @ExceptionHandler(PlayerNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView handlePlayerNotFound(PlayerNotFoundException ex) {

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("statusCode", 404);

        mav.setViewName("players/error/error");

        return mav;
    }


    // COACH NOT FOUND
    @ExceptionHandler(CoachNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView handleCoachNotFound(CoachNotFoundException ex) {

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("statusCode", 404);

        mav.setViewName("coaches/error/error");

        return mav;
    }


    // TEAM DOCTOR NOT FOUND
    @ExceptionHandler(TeamDoctorNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView handleTeamDoctorNotFound(TeamDoctorNotFoundException ex) {

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("statusCode", 404);

        mav.setViewName("teamDoctors/error/error");

        return mav;
    }


    // TEAM MANAGER NOT FOUND
    @ExceptionHandler(TeamManagerNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView handleTeamManagerNotFound(TeamManagerNotFoundException ex) {

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("statusCode", 404);

        mav.setViewName("teamManagers/error/error");

        return mav;
    }


    // TREASURER NOT FOUND
    @ExceptionHandler(TreasurerNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView handleTreasurerNotFound(TreasurerNotFoundException ex) {

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("statusCode", 404);

        mav.setViewName("treasurers/error/error");

        return mav;
    }


    // SECRETARY NOT FOUND
    @ExceptionHandler(SecretaryNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView handleSecretaryNotFound(SecretaryNotFoundException ex) {

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("statusCode", 404);

        mav.setViewName("secretaries/error/error");

        return mav;
    }


    // USER NOT FOUND
    @ExceptionHandler(UserNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView handleUserNotFound(UserNotFoundException ex) {

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("statusCode", 404);

        mav.setViewName("error/error");

        return mav;
    }


    // ALREADY EXISTS
    @ExceptionHandler(AlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ModelAndView handleAlreadyExists(AlreadyExistsException ex) {

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage", ex.getMessage());
        mav.addObject("statusCode", 409);

        mav.setViewName("error/error");

        return mav;
    }


    // FILE SIZE EXCEEDED
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    public ModelAndView handleMaxUploadSizeExceeded(
            MaxUploadSizeExceededException ex) {

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage",
                "The uploaded file exceeds the maximum allowed size.");

        mav.addObject("statusCode", 413);

        mav.setViewName("error/error");

        return mav;
    }


    // GENERAL UNEXPECTED EXCEPTION
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ModelAndView handleGeneralException(Exception ex) {

        ModelAndView mav = new ModelAndView();

        mav.addObject("errorMessage",
                "Something went wrong. Please try again later.");

        mav.addObject("statusCode", 500);

        mav.setViewName("error/error");

        return mav;
    }

}