package com.epam.edp.demo.dto;

import com.epam.edp.demo.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserRespondBody {
    private String userId;
    private String name;
    private Role role;
    private String email;
}
