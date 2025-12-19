
package com.partsdepot.user.model.dto;

import lombok.Data;

@Data
public class PasswordUpdateRequest {
    private String newHashedPassword;
}
