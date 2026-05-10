package dev.gabriel.ControlFinance.service;

import dev.gabriel.ControlFinance.dto.CategoryRequestDTO;
import dev.gabriel.ControlFinance.dto.CategoryResponseDTO;
import dev.gabriel.ControlFinance.exception.ResourceNotFoundException;
import dev.gabriel.ControlFinance.model.Category;
import dev.gabriel.ControlFinance.model.User;
import dev.gabriel.ControlFinance.repository.CategoryRepository;
import dev.gabriel.ControlFinance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import dev.gabriel.ControlFinance.exception.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public CategoryResponseDTO create(CategoryRequestDTO dto, Long userId){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        Category category = new Category();
        category.setName(dto.name());
        category.setType(dto.type());
        category.setUser(user);

        Category saved = categoryRepository.save(category);
        return toDTO(saved);
    }

    public List<CategoryResponseDTO> findAllByUser(Long userId){
        return categoryRepository.findByUserId(userId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public CategoryResponseDTO update(Long id, CategoryRequestDTO dto, Long userId) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (!category.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Acesso negado");
        }

        category.setName(dto.name());
        category.setType(dto.type());

        return toDTO(categoryRepository.save(category));
    }

    public void delete(Long id, Long userId){
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (!category.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Acesso negado");
        }
        categoryRepository.delete(category);
    }

    private CategoryResponseDTO toDTO(Category category) {
        return new CategoryResponseDTO(category.getId(), category.getName(), category.getType());
    }
}
