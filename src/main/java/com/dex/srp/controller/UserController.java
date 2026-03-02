package com.dex.srp.controller;

import com.dex.srp.annotation.Idempotent;
import com.dex.srp.domain.EntityStatus;
import com.dex.srp.domain.dto.UserDto;
import com.dex.srp.domain.dto.crud.UserCreateDTO;
import com.dex.srp.domain.dto.crud.UserUpdateDTO;
import com.dex.srp.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserDto> save(@Valid @RequestBody UserCreateDTO userDto) {
        return ResponseEntity.ok(new UserDto(userService.save(userDto.email(), userDto.username(), userDto.age())));
    }

    @GetMapping
    public ResponseEntity<List<UserDto>> findAll() {
        return ResponseEntity.ok(userService.findAll().stream().map(UserDto::new).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDto> findById(@PathVariable long id) {
        return ResponseEntity.ok(new UserDto(userService.findById(id)));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<UserDto> update(@PathVariable long id, @Valid @RequestBody UserUpdateDTO dto) {
        return ResponseEntity.ok(new UserDto(userService.update(id, dto.username(), dto.age())));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) {
        userService.delete(id);
    }

    @GetMapping("/{id}/status")
    @ResponseStatus(HttpStatus.OK)
    public Map<String, EntityStatus> getStatus(@PathVariable long id) {
        return Map.of("status", userService.getStatus(id));
    }

    @PostMapping("/{id}/status")
    @ResponseStatus(HttpStatus.OK)
    public void setStatus(@PathVariable long id, @RequestBody Map<String, Object> requestBody) {
        EntityStatus status = EntityStatus.valueOf(requestBody.get("status").toString());
        userService.setStatus(id, status);
    }

    @PostMapping("/{id}/addYear")
    @Idempotent
    public ResponseEntity<UserDto> addYear(@PathVariable long id) {
        return ResponseEntity.ok(new UserDto(userService.addYear(id)));
    }
}
