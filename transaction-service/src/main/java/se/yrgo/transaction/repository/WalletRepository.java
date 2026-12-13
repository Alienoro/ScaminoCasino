package se.yrgo.transaction.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import se.yrgo.transaction.model.Wallet;

import java.util.Optional;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByUserId(Long userId);
    boolean existsByUserId(Long userId);
}
