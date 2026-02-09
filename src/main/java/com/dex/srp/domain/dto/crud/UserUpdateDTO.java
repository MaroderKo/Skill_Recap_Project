package com.dex.srp.domain.dto.crud;

import com.dex.srp.domain.EntityStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.hibernate.validator.constraints.Length;

public record UserUpdateDTO(
        @Length(min = 5, max = 255, message = "Username length must be >= 5 and <= 255 characters long") String username,
        @Min(value = 0, message = "Age must be >= 0") @Max(value = 100, message = "Age must be <= 100") Integer age,
        @Length(max = 50) EntityStatus status
) {
}
