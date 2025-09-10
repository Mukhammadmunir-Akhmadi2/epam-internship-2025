package com.epam.edp.demo.service;

import com.epam.edp.demo.dto.SignInRequestBody;
import com.epam.edp.demo.dto.SignInRespondBody;
import com.epam.edp.demo.dto.SignUpRequestBody;

public interface AuthService {
    SignInRespondBody login(SignInRequestBody user);
    String signup(SignUpRequestBody user);
}
