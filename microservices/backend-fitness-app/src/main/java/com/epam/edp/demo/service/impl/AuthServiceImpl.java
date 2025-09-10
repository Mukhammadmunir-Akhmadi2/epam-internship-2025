package com.epam.edp.demo.service.impl;

import com.epam.edp.demo.dto.SignInRequestBody;
import com.epam.edp.demo.dto.SignInRespondBody;
import com.epam.edp.demo.dto.SignUpRequestBody;
import com.epam.edp.demo.dto.UserRespondBody;
import com.epam.edp.demo.enums.Role;
import com.epam.edp.demo.exceptions.UserAlreadyExitsException;
import com.epam.edp.demo.mapper.UserMapper;
import com.epam.edp.demo.model.UserProfile;
import com.epam.edp.demo.security.JwtTokenProvider;
import com.epam.edp.demo.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;

    private final UserServiceImpl userService;

    private final JwtTokenProvider jwtTokenProvider;

    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthServiceImpl(AuthenticationManager authenticationManager, UserServiceImpl userService, JwtTokenProvider jwtTokenProvider, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userService = userService;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = passwordEncoder;
    }

    public SignInRespondBody login(SignInRequestBody user) {
        user.setEmail(user.getEmail().toLowerCase());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        user.getEmail(),
                        user.getPassword()
                )
        );
        return authenticate(user);
    }

    private SignInRespondBody authenticate(SignInRequestBody request) {
        UserProfile user = userService.getUserByEmail(request.getEmail())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid email or password"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid email or password");
        }
        String jwtToken = jwtTokenProvider.generateJwtToken(user);

        UserRespondBody userDetails = new UserRespondBody();
        userDetails.setUserId(user.getUserId());
        userDetails.setName(user.getFirstName() + " " + user.getLastName());
        userDetails.setRole(user.getRole());
        userDetails.setEmail(user.getEmail());

        SignInRespondBody respond = new SignInRespondBody();
        respond.setUser(userDetails);
        respond.setToken(jwtToken);

        return respond;
    }
    public String signup(SignUpRequestBody user) {
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEmail(user.getEmail().toLowerCase());

        UserProfile userProfile = this.handleExistingUser(user.getEmail());

        userProfile = this.createOrUpdateUserProfile(user, userProfile);

        this.userService.saveUser(userProfile);

        return "User successfully registered";
    }


    private UserProfile handleExistingUser(String email) {
        Optional<UserProfile> tempProfile = this.userService.getUserByEmail(email);
        if (tempProfile.isPresent()) {
            if (!tempProfile.get().isAccountCreated()) {
                this.userService.deleteUser(tempProfile.get().getUserId());
                return UserMapper.tempUserToUserProfile(tempProfile.get());
            } else {
                throw new UserAlreadyExitsException("User already exists");
            }
        }
        return null;
    }

    private UserProfile createOrUpdateUserProfile(SignUpRequestBody requestBody, UserProfile existingUser) {
        UserProfile userProfile = UserMapper.signUpToUserProfile(requestBody, existingUser);
        userProfile.setRole(existingUser == null ? Role.USER : Role.COACH);
        userProfile.setUserId(existingUser != null ? existingUser.getUserId(): null);
        userProfile.setAccountCreated(true);

        return userProfile;
    }

}
