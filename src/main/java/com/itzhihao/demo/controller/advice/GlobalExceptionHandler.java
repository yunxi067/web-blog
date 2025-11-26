package com.itzhihao.demo.controller.advice;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import com.itzhihao.demo.service.exception.ServiceException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(ServiceException.class)
    public ModelAndView handleServiceException(ServiceException ex,
                                               HttpServletRequest request,
                                               HttpServletResponse response) {
        response.setStatus(HttpStatus.BAD_REQUEST.value());
        log.warn("业务异常: uri={}, msg={}", request.getRequestURI(), ex.getMessage());
        ModelAndView mv = new ModelAndView("error/business");
        mv.addObject("timestamp", LocalDateTime.now());
        mv.addObject("path", request.getRequestURI());
        mv.addObject("message", ex.getMessage());
        return mv;
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleUnhandledException(Exception ex,
                                                 HttpServletRequest request,
                                                 HttpServletResponse response) {
        response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
        log.error("系统异常: uri={}", request.getRequestURI(), ex);
        ModelAndView mv = new ModelAndView("error/500");
        mv.addObject("timestamp", LocalDateTime.now());
        mv.addObject("path", request.getRequestURI());
        mv.addObject("message", ex.getMessage());
        return mv;
    }
}

