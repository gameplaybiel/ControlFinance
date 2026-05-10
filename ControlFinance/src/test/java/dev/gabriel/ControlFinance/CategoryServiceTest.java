package dev.gabriel.ControlFinance;

import dev.gabriel.ControlFinance.dto.CategoryRequestDTO;
import dev.gabriel.ControlFinance.dto.CategoryResponseDTO;
import dev.gabriel.ControlFinance.exception.AccessDeniedException;
import dev.gabriel.ControlFinance.exception.ResourceNotFoundException;
import dev.gabriel.ControlFinance.model.Category;
import dev.gabriel.ControlFinance.model.User;
import dev.gabriel.ControlFinance.repository.CategoryRepository;
import dev.gabriel.ControlFinance.repository.UserRepository;
import dev.gabriel.ControlFinance.service.CategoryService;
import dev.gabriel.ControlFinance.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static dev.gabriel.ControlFinance.model.TransactionType.EXPENSE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CategoryServiceTest {

    @Mock
    private CategoryRepository  categoryRepository;

    @Mock
    private UserService userService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CategoryService categoryService;

    private User user;
    private Category category;

    @BeforeEach
    void setUp(){
        user = new User();
        user.setId(1L);
        user.setUsername("gabriel");

        category = new Category();
        category.setId(1L);
        category.setName("Alimentação");
        category.setType(EXPENSE);
        category.setUser(user);
    }

    @Test
    void deveCriarCategoriaComSucesso(){
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.save(any(Category.class))).thenReturn(category);

        CategoryResponseDTO response = categoryService.create(
                new CategoryRequestDTO("Alimentação", EXPENSE), 1L);

        assertThat(response.name()).isEqualTo("Alimentação");
        assertThat(response.type()).isEqualTo(EXPENSE);
    }

    @Test
    void deveLancarExcecaoQuandoUsuarioNaoEncontradoAoCriarCategoria() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.create(
                new CategoryRequestDTO("Alimentação", EXPENSE), 99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Usuário não encontrado");
    }

    @Test
    void deveLancarExcecaoAoDeletarCategoriaDeOutroUsuario() {
        User outroUsuario = new User();
        outroUsuario.setId(2L);
        category.setUser(outroUsuario);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        assertThatThrownBy(() -> categoryService.delete(1L, 1L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Acesso negado");
    }

    @Test
    void deveLancarExcecaoQuandoCategoriaNaoEncontrada() {
        when(categoryRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.delete(99L, 1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Categoria não encontrada");
    }

    @Test
    void deveListarCategoriasPorUsuario() {
        when(categoryRepository.findByUserId(1L)).thenReturn(List.of(category));

        List<CategoryResponseDTO> result = categoryService.findAllByUser(1L);

        assertThat(result.size()).isEqualTo(1);
        assertThat(result.get(0).name()).isEqualTo("Alimentação");
    }
}
