package com.globalclassroom.exception;

import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;

import javax.servlet.http.HttpServletResponse;

/** Maps common MVC routing and parameter errors to the branded error views. */
@ControllerAdvice
public class MvcErrorHandler {

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, TypeMismatchException.class,
            NumberFormatException.class, MissingServletRequestParameterException.class})
    public ModelAndView handleBadRequest(Exception exception, HttpServletResponse response) {
        return error(response, HttpStatus.BAD_REQUEST, "Invalid Request",
                "The request contains a missing or invalid parameter.");
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public ModelAndView handleNotFound(NoHandlerFoundException exception, HttpServletResponse response) {
        return error(response, HttpStatus.NOT_FOUND, "Page Not Found",
                "The page you are looking for could not be found or may have been moved.");
    }

    private ModelAndView error(HttpServletResponse response, HttpStatus status, String title, String message) {
        response.setStatus(status.value());
        ModelAndView model = new ModelAndView("error/" + status.value());
        model.addObject("errorCode", status.value());
        model.addObject("errorTitle", title);
        model.addObject("errorMessage", message);
        return model;
    }
}
