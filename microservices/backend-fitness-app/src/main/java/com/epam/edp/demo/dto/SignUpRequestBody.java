package com.epam.edp.demo.dto;

import com.epam.edp.demo.enums.ActivityType;
import com.epam.edp.demo.enums.Target;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class SignUpRequestBody {
    @Pattern(regexp = "^([A-Za-z0-9]+(\\.?|_?)){1,3}([A-Za-z0-9])@([A-Za-z]+\\.?){1,2}([A-Za-z]{2,})$",
            message = "Invalid email format")
    @NotNull(message = "Email cannot be empty")
    private String email;
    @NotNull(message = "First name cannot be empty")
    @Size(min = 3, max = 50, message = "First name must be between 3 and 50 characters")
    private String firstName;
    @NotNull(message = "Last name cannot be empty")
    @Size(min = 3, max = 50, message = "Last name must be between 3 and 50 characters")
    private String lastName;
    @Pattern(regexp = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
            message = "Password must be at least 8 characters long, contain one uppercase letter, one lowercase letter, one digit, and one special character (@$!%*?&).")
    @NotNull(message = "Password cannot be empty")
    private String password;
    @NotNull(message = "Preferable activity cannot be empty")
    private ActivityType preferableActivity;
    @NotNull(message = "Target cannot be empty")
    private Target target;
}
