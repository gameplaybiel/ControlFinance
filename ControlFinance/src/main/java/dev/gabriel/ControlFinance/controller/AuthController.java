package dev.gabriel.ControlFinance.controller;

import dev.gabriel.ControlFinance.dto.UserRequestDTO;
import dev.gabriel.ControlFinance.dto.UserResponseDTO;
import dev.gabriel.ControlFinance.service.AuthService;
import dev.gabriel.ControlFinance.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@RequestBody @Valid UserRequestDTO dto){
        return ResponseEntity.status(CREATED).body(userService.create(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody @Valid UserRequestDTO dto) {
        String token = authService.login(dto);
        return ResponseEntity.ok(Map.of("token", token));
    }
}
