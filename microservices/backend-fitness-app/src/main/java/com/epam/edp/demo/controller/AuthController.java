package com.epam.edp.demo.controller;

import com.epam.edp.demo.dto.SignInRequestBody;
import com.epam.edp.demo.dto.SignInRespondBody;
import com.epam.edp.demo.dto.SignUpRequestBody;
import com.epam.edp.demo.exceptions.UserAlreadyExitsException;
import com.epam.edp.demo.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static com.epam.edp.demo.utils.ValidationUtils.validate;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Autowired
    private AuthService authService;


    @PostMapping("/sign-up")
    public ResponseEntity<?> signUp(@Valid @RequestBody SignUpRequestBody requestBody, BindingResult result) {
        ResponseEntity<?> errors = validate(result);
        if (errors != null) {
            return ResponseEntity.status(400).body(errors);
        }
        try {
            String respond = authService.signup(requestBody);
            return ResponseEntity.ok(Map.of("message", respond));
        } catch (UserAlreadyExitsException e) {
            return ResponseEntity.status(409).body(Map.of("message" , e.getMessage()));
        }
    }

    @PostMapping("/sign-in")
    public ResponseEntity<?> signIn(@Valid @RequestBody SignInRequestBody requestBody, BindingResult result) {
        ResponseEntity<?> errors = validate(result);
        if (errors != null) {
            return ResponseEntity.status(400).body(errors);
        }
        SignInRespondBody respondBody = authService.login(requestBody);
        return ResponseEntity.ok(respondBody);
    }
}