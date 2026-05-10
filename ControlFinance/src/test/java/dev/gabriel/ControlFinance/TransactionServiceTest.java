package dev.gabriel.ControlFinance;

import dev.gabriel.ControlFinance.dto.TransactionRequestDTO;
import dev.gabriel.ControlFinance.dto.TransactionResponseDTO;
import dev.gabriel.ControlFinance.exception.AccessDeniedException;
import dev.gabriel.ControlFinance.exception.BusinessException;
import dev.gabriel.ControlFinance.model.Category;
import dev.gabriel.ControlFinance.model.Transaction;
import dev.gabriel.ControlFinance.model.User;
import dev.gabriel.ControlFinance.repository.CategoryRepository;
import dev.gabriel.ControlFinance.repository.TransactionRepository;
import dev.gabriel.ControlFinance.repository.UserRepository;
import dev.gabriel.ControlFinance.service.TransactionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;

import static dev.gabriel.ControlFinance.model.TransactionType.EXPENSE;
import static dev.gabriel.ControlFinance.model.TransactionType.INCOME;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TransactionService transactionService;

    private User user;
    private Category category;
    private Transaction transaction;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("gabriel");

        category = new Category();
        category.setId(1L);
        category.setName("Alimentação");
        category.setType(EXPENSE);
        category.setUser(user);

        transaction = new Transaction();
        transaction.setId(1L);
        transaction.setDescription("Almoço");
        transaction.setAmount(new BigDecimal("35.90"));
        transaction.setDate(LocalDate.of(2026, 5, 8));
        transaction.setType(EXPENSE);
        transaction.setCategory(category);
        transaction.setUser(user);
    }

    @Test
    void deveCriarTransacaoComSucesso() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(transactionRepository.save(any(Transaction.class))).thenReturn(transaction);

        TransactionResponseDTO response = transactionService.create(
                new TransactionRequestDTO("Almoço", new BigDecimal("35.90"),
                        LocalDate.of(2026, 5, 8), EXPENSE, 1L), 1L);

        assertThat(response.description()).isEqualTo("Almoço");
        assertThat(response.amount()).isEqualTo(new BigDecimal("35.90"));
    }

    @Test
    void deveLancarExcecaoQuandoCategoriaDeOutroUsuario() {
        User outroUsuario = new User();
        outroUsuario.setId(2L);
        category.setUser(outroUsuario);

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        assertThatThrownBy(() -> transactionService.create(
                new TransactionRequestDTO("Almoço", new BigDecimal("35.90"),
                        LocalDate.of(2026, 5, 8), EXPENSE, 1L), 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Categoria não pertence ao usuário");
    }

    @Test
    void deveLancarExcecaoAoDeletarTransacaoDeOutroUsuario() {
        User outroUsuario = new User();
        outroUsuario.setId(2L);
        transaction.setUser(outroUsuario);

        when(transactionRepository.findById(1L)).thenReturn(Optional.of(transaction));

        assertThatThrownBy(() -> transactionService.delete(1L, 1L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessage("Acesso negado");
    }

    @Test
    void deveRetornarSummaryCorretamente() {
        when(transactionRepository.sumByUserIdAndType(1L, INCOME))
                .thenReturn(new BigDecimal("100.00"));
        when(transactionRepository.sumByUserIdAndType(1L, EXPENSE))
                .thenReturn(new BigDecimal("35.90"));

        Map<String, BigDecimal> summary = transactionService.getSummary(1L);

        assertThat(summary.get("income")).isEqualTo(new BigDecimal("100.00"));
        assertThat(summary.get("expense")).isEqualTo(new BigDecimal("35.90"));
        assertThat(summary.get("balance")).isEqualTo(new BigDecimal("64.10"));
    }

    @Test
    void deveRetornarZeroNoSummaryQuandoNaoHaTransacoes() {
        when(transactionRepository.sumByUserIdAndType(any(), any())).thenReturn(null);

        Map<String, BigDecimal> summary = transactionService.getSummary(1L);

        assertThat(summary.get("income")).isEqualTo(BigDecimal.ZERO);
        assertThat(summary.get("expense")).isEqualTo(BigDecimal.ZERO);
        assertThat(summary.get("balance")).isEqualTo(BigDecimal.ZERO);
    }
}
