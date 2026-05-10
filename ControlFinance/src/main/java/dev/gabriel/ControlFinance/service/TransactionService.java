package dev.gabriel.ControlFinance.service;

import dev.gabriel.ControlFinance.dto.TransactionRequestDTO;
import dev.gabriel.ControlFinance.dto.TransactionResponseDTO;
import dev.gabriel.ControlFinance.exception.AccessDeniedException;
import dev.gabriel.ControlFinance.exception.BusinessException;
import dev.gabriel.ControlFinance.exception.ResourceNotFoundException;
import dev.gabriel.ControlFinance.model.Category;
import dev.gabriel.ControlFinance.model.Transaction;
import dev.gabriel.ControlFinance.model.TransactionType;
import dev.gabriel.ControlFinance.model.User;
import dev.gabriel.ControlFinance.repository.CategoryRepository;
import dev.gabriel.ControlFinance.repository.TransactionRepository;
import dev.gabriel.ControlFinance.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository  userRepository;

    public TransactionResponseDTO create(TransactionRequestDTO dto, Long userId){
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));

        Category category = categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (!category.getUser().getId().equals(user.getId())) {
            throw new BusinessException("Categoria não pertence ao usuário");
        }

        Transaction transaction = new Transaction();
        transaction.setDescription(dto.description());
        transaction.setAmount(dto.amount());
        transaction.setDate(dto.date());
        transaction.setType(dto.type());
        transaction.setCategory(category);
        transaction.setUser(user);

        return toDTO(transactionRepository.save(transaction));
    }

    public List<TransactionResponseDTO> findAllByUser(Long userId){
        return transactionRepository.findByUserId(userId)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public List<TransactionResponseDTO> findByPeriod(Long userId, LocalDate start, LocalDate end) {
        return transactionRepository.findByUserIdAndDateBetween(userId, start, end)
                .stream()
                .map(this::toDTO)
                .toList();
    }

    public Map<String, BigDecimal> getSummary(Long userId){
        BigDecimal income = Optional.ofNullable(
                transactionRepository.sumByUserIdAndType(userId, TransactionType.INCOME)
        ).orElse(BigDecimal.ZERO);

        BigDecimal expense = Optional.ofNullable(
                transactionRepository.sumByUserIdAndType(userId, TransactionType.EXPENSE)
        ).orElse(BigDecimal.ZERO);

        return Map.of(
                "income", income,
                "expense", expense,
                "balance",  income.subtract(expense)
        );
    }

    public TransactionResponseDTO update(Long id, TransactionRequestDTO dto, Long userId) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transação não encontrada"));

        if (!transaction.getUser().getId().equals(userId)) {
            throw new AccessDeniedException("Acesso negado");
        }

        Category category = categoryRepository.findById(dto.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));

        if (!category.getUser().getId().equals(userId)) {
            throw new BusinessException("Categoria não pertence ao usuário");
        }

        transaction.setDescription(dto.description());
        transaction.setAmount(dto.amount());
        transaction.setDate(dto.date());
        transaction.setType(dto.type());
        transaction.setCategory(category);

        return toDTO(transactionRepository.save(transaction));
    }

    public void delete(Long id, Long userId){
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Transação não encontrada"));

        if (!transaction.getUser().getId().equals(userId)){
            throw new AccessDeniedException("Acesso negado");
        }

        transactionRepository.delete(transaction);
    }

    private TransactionResponseDTO toDTO(Transaction t){
        return new TransactionResponseDTO(
                t.getId(),
                t.getDescription(),
                t.getAmount(),
                t.getDate(),
                t.getType(),
                t.getCategory().getName()
        );
    }
}
