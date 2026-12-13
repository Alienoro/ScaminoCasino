package se.yrgo.transaction.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.transaction.model.Transaction;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    List<Transaction> findByWalletIdOrderByTimestampDesc(Long walletId);
    List<Transaction> findByWalletUserIdOrderByTimestampDesc(Long userId);
    List<Transaction> findByGameSessionId(Long gameSessionId);
}
