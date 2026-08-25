package com.hotel.stayease.controller;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleRuntime_returns400WithErrorMessage() {
        ResponseEntity<?> resp = handler.handleRuntime(new RuntimeException("boom"));
        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) resp.getBody();
        assertNotNull(body);
        assertEquals("boom", body.get("error"));
    }

    @Test
    void handleValidation_returnsFieldErrors() throws Exception {
        BeanPropertyBindingResult br = new BeanPropertyBindingResult(new Object(), "obj");
        br.addError(new FieldError("obj", "email", "must not be blank"));
        br.addError(new FieldError("obj", "password", "size must be >= 6"));

        Method dummy = Object.class.getMethod("toString");
        var parameter = new org.springframework.core.MethodParameter(dummy, -1);
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(parameter, br);

        ResponseEntity<?> resp = handler.handleValidation(ex);
        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> body = (Map<String, Object>) resp.getBody();
        assertNotNull(body);
        assertEquals("validation_failed", body.get("error"));
        @SuppressWarnings("unchecked")
        Map<String, String> details = (Map<String, String>) body.get("details");
        assertEquals("must not be blank", details.get("email"));
        assertEquals("size must be >= 6", details.get("password"));
    }
}

