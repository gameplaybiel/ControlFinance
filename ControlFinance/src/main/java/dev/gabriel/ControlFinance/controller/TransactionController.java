package dev.gabriel.ControlFinance.controller;

import dev.gabriel.ControlFinance.dto.TransactionRequestDTO;
import dev.gabriel.ControlFinance.dto.TransactionResponseDTO;
import dev.gabriel.ControlFinance.service.TransactionService;
import dev.gabriel.ControlFinance.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/transaction")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;
    private final UserService userService;

    @PostMapping
    public ResponseEntity<TransactionResponseDTO> create(
            @RequestBody @Valid TransactionRequestDTO dto,
            Authentication authentication
            ){
        Long userId = getUserId(authentication);
        return ResponseEntity.status(CREATED).body(transactionService.create(dto, userId));
    }

    @GetMapping("/period")
    public ResponseEntity<List<TransactionResponseDTO>> findByPeriod(
            @RequestParam LocalDate start,
            @RequestParam LocalDate end,
            Authentication authentication){
        Long userId = getUserId(authentication);
        return ResponseEntity.ok(transactionService.findByPeriod(userId, start, end));
    }

    @GetMapping("/sumary")
    public ResponseEntity<Map<String, BigDecimal>> getSumary(Authentication authentication){
        Long userId = getUserId(authentication);
        return ResponseEntity.ok(transactionService.getSummary(userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TransactionResponseDTO> update(
            @PathVariable Long id,
            @RequestBody @Valid TransactionRequestDTO dto,
            Authentication authentication){
        Long userId = getUserId(authentication);
        return ResponseEntity.ok(transactionService.update(id, dto, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            Authentication authentication){
        Long userId = getUserId(authentication);
        transactionService.delete(id, userId);
        return ResponseEntity.noContent().build();
    }

    private Long getUserId(Authentication authentication){
        String username = authentication.getName();
        return userService.findByUsername(username).id();
    }
}
