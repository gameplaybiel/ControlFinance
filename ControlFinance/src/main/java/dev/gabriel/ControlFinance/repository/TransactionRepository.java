package dev.gabriel.ControlFinance.repository;

import dev.gabriel.ControlFinance.model.Transaction;
import dev.gabriel.ControlFinance.model.TransactionType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByUserId(Long id);
    List<Transaction>  findByUserIdAndType(Long userId, TransactionType type);

    // Filtrar por período
    List<Transaction> findByUserIdAndDateBetween(Long userId, LocalDate start, LocalDate end);

    // Para o sumary (saldo)
    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.id = :userId AND t.type = :type")
    BigDecimal sumByUserIdAndType(@Param("userId") Long userId, @Param("type") TransactionType type);
}
