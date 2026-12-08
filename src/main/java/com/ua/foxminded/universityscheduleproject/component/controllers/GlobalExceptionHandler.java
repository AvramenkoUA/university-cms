package com.ua.foxminded.universityscheduleproject.component.controllers;

import com.ua.foxminded.universityscheduleproject.exceptions.*;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
class GlobalHandlerException {
    @ExceptionHandler({UserAlreadyHasRoleException.class,
        AdminRoleChangingException.class})
    public String userRoleExceptionHandler(
        ServiceException ex,
        RedirectAttributes redirectAttributes
    ) {
        redirectAttributes.addFlashAttribute("error", ex.getMessage());

        return "redirect:/users/all";
    }

    @ExceptionHandler(CourseNameAlreadyExistsException.class)
    public String courseWithTheSameNameAlreadyExists(
        ServiceException ex,
        RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", ex.getMessage());

        return "redirect:/courses/all";
    }

    @ExceptionHandler(CourseDescriptionAlreadyExistsException.class)
    public String courseWithTheDescriptionNameAlreadyExists(
        ServiceException ex,
        RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", ex.getMessage());

        return "redirect:/courses/all";
    }

    @ExceptionHandler(EmptyInfoFieldException.class)
    public String courseInfoShouldNotBeBlank(
        ServiceException ex,
        RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("error", ex.getMessage());

        return "redirect:/courses/all";
    }

    @ExceptionHandler(CourseNotFoundException.class)
    public String courseNotFound(
        ServiceException ex,
        RedirectAttributes redirectAttributes
    ) {
        redirectAttributes.addFlashAttribute("error", ex.getMessage());

        return "redirect:/courses/all";
    }
}
