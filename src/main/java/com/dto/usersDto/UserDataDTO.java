package com.dto.usersDto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserDataDTO {
    Integer id;
    String name;
    String surname;
    String email;
    private Boolean active;
}
