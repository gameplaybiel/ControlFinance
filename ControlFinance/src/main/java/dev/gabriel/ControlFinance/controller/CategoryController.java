package dev.gabriel.ControlFinance.controller;

import dev.gabriel.ControlFinance.dto.CategoryRequestDTO;
import dev.gabriel.ControlFinance.dto.CategoryResponseDTO;
import dev.gabriel.ControlFinance.service.CategoryService;
import dev.gabriel.ControlFinance.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequestMapping("/category")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;
    private final UserService  userService;

    @PostMapping
    public ResponseEntity<CategoryResponseDTO> create(
            @RequestBody @Valid CategoryRequestDTO dto,
            Authentication authentication) {
        Long userId = getUserId(authentication);
        return ResponseEntity.status(CREATED).body(categoryService.create(dto, userId));
    }

    @GetMapping
    public ResponseEntity<List<CategoryResponseDTO>> findAll(Authentication authentication) {
        Long userId = getUserId(authentication);
        return ResponseEntity.ok(categoryService.findAllByUser(userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponseDTO> update(
            @PathVariable Long id,
            @RequestBody @Valid CategoryRequestDTO dto,
            Authentication authentication
    ){
        Long userId = getUserId(authentication);
        return ResponseEntity.ok(categoryService.update(id, dto, userId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            Authentication authentication
    ){
        Long userId = getUserId(authentication);
        categoryService.delete(id, userId);
        return ResponseEntity.noContent().build();
    }

    private Long getUserId(Authentication authentication){
        String username = authentication.getName();
        return userService.findByUsername(username).id();
    }
}
