package com.dex.srp.validation;

import com.dex.srp.domain.dto.crud.UserCreateDTO;
import com.dex.srp.domain.dto.crud.UserUpdateDTO;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;

import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = ValidationAutoConfiguration.class)
class UserDTOValidationTest {

    @Autowired
    private Validator validator;

    private Set<String> getValidationConstraintsErrorList(Object userDto) {
        Set<ConstraintViolation<Object>> violations = validator.validate(userDto);
        return violations.stream().map(ConstraintViolation::getMessage).collect(Collectors.toSet());
    }


    @Test
    void testNullValuesOnCreate() {
        UserCreateDTO userDto = new UserCreateDTO(null, null, null);

        var violations = getValidationConstraintsErrorList(userDto);
        assertThat(violations).hasSize(2)
                .contains("Email is mandatory")
                .contains("Username must not be blank");
    }

    @Test
    void testNullValuesOnUpdate() {
        UserUpdateDTO userDto = new UserUpdateDTO(null, null, null);

        var violations = getValidationConstraintsErrorList(userDto);
        assertThat(violations).isEmpty();
    }

    @Test
    void testValidationOnCreate() {
        // Test min constraints
        UserCreateDTO userDto = new UserCreateDTO("a@aa.a", "a", -1);

        var violations = getValidationConstraintsErrorList(userDto);
        assertThat(violations).hasSize(3)
                .contains("Age must be >= 0")
                .contains("Email length must be >= 8 and <= 320 characters long")
                .contains("Username length must be >= 5 and <= 255 characters long");

        //test max constraints

        userDto = new UserCreateDTO("a".repeat(321), "a".repeat(256), 101);
        violations = getValidationConstraintsErrorList(userDto);
        assertThat(violations).hasSize(4)
                .contains("Age must be <= 100")
                .contains("Email length must be >= 8 and <= 320 characters long")
                .contains("Email must be in proper email format")
                .contains("Username length must be >= 5 and <= 255 characters long");

    }

    @Test
    void testValidationOnUpdate() {
        // Test min constraints
        UserUpdateDTO userDto = new UserUpdateDTO("a", -1, null);

        var violations = getValidationConstraintsErrorList(userDto);

        assertThat(violations).hasSize(2)
                .contains("Age must be >= 0")
                .contains("Username length must be >= 5 and <= 255 characters long");

        //test max constraints

        userDto = new UserUpdateDTO("a".repeat(256), 101, null);
        violations = getValidationConstraintsErrorList(userDto);
        assertThat(violations).hasSize(2)
                .contains("Age must be <= 100")
                .contains("Username length must be >= 5 and <= 255 characters long");

    }


}
