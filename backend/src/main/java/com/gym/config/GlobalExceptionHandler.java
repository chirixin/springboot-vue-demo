// com.gym.config.GlobalExceptionHandler.java

package com.gym.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, Object> resp = new HashMap<>();
        resp.put("success", false);

        // 只取第一个校验错误，避免前端显示一堆
        FieldError fieldError = ex.getBindingResult().getFieldError();
        if (fieldError != null) {
            resp.put("message", fieldError.getDefaultMessage());
        } else {
            resp.put("message", "参数校验失败");
        }

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(resp);
    }
}