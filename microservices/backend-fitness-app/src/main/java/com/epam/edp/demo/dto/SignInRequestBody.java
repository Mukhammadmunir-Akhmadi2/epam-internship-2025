package com.epam.edp.demo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignInRequestBody {
    @Pattern(regexp = "^([A-Za-z0-9]+(\\.?|_?)){1,3}([A-Za-z0-9])@([A-Za-z]+\\.?){1,2}([A-Za-z]{2,})$",
            message = "Invalid email format")
    @NotNull(message = "Email cannot be empty")
    private String email;
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must be at least 8 characters long, contain one uppercase letter, one lowercase letter, one digit, and one special character (@$!%*?&).")
    @NotNull(message = "Password cannot be empty")
    private String password;
}