package com.dex.srp.domain.dto.crud;

import com.dex.srp.domain.ValidationGroup;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.Length;

public record UserCreateDTO(
        @Email(message = "Email must be in proper email format") @Length(min = 8, max = 320, message = "Email length must be >= 8 and <= 320 characters long") @NotBlank(message = "Email is mandatory") String email,
        @NotBlank(message = "Username must not be blank", groups = {ValidationGroup.OnCreate.class}) @Length(min = 5, max = 255, message = "Username length must be >= 5 and <= 255 characters long") String username,
        @Min(value = 0, message = "Age must be >= 0") @Max(value = 100, message = "Age must be <= 100") Integer age
) {
}
