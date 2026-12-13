package se.yrgo.transaction.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.yrgo.transaction.dto.TransactionRequest;
import se.yrgo.transaction.dto.UpdateTransactionRequest;
import se.yrgo.transaction.exception.InsufficientFundsException;
import se.yrgo.transaction.exception.ResourceNotFoundException;
import se.yrgo.transaction.model.Transaction;
import se.yrgo.transaction.model.TransactionType;
import se.yrgo.transaction.model.Wallet;
import se.yrgo.transaction.repository.TransactionRepository;
import se.yrgo.transaction.repository.WalletRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final WalletRepository walletRepository;

    @Transactional
    public Transaction createTransaction(TransactionRequest request) {
        Wallet wallet = walletRepository.findByUserId(request.userId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Ingen plånbok hittades för userId " + request.userId()));

        if (request.type() == TransactionType.WITHDRAWAL || request.type() == TransactionType.BET) {
            if (wallet.getBalance().compareTo(request.amount()) < 0) {
                throw new InsufficientFundsException("Otillräckligt saldo i plånboken");
            }
            wallet.setBalance(wallet.getBalance().subtract(request.amount()));
        } else if (request.type() == TransactionType.DEPOSIT || request.type() == TransactionType.WIN) {
            wallet.setBalance(wallet.getBalance().add(request.amount()));
        }

        Transaction transaction = Transaction.builder()
                .wallet(wallet)
                .type(request.type())
                .amount(request.amount())
                .gameSessionId(request.gameSessionId())
                .description(request.description())
                .build();

        wallet.getTransactions().add(transaction);
        walletRepository.save(wallet);

        return transaction;
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public Transaction getTransactionById(Long id) {
        return transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaktion med id " + id + " hittades inte"));
    }

    public List<Transaction> getTransactionsByUserId(Long userId) {
        return transactionRepository.findByWalletUserIdOrderByTimestampDesc(userId);
    }

    public List<Transaction> getTransactionsByGameSessionId(Long gameSessionId) {
        return transactionRepository.findByGameSessionId(gameSessionId);
    }

    @Transactional
    public Transaction updateTransaction(Long id, UpdateTransactionRequest request) {
        Transaction transaction = getTransactionById(id);
        if (request.description() != null) {
            transaction.setDescription(request.description());
        }
        return transactionRepository.save(transaction);
    }

    @Transactional
    public void deleteTransaction(Long id) {
        Transaction transaction = getTransactionById(id);
        Wallet wallet = transaction.getWallet();
        wallet.getTransactions().remove(transaction);
        walletRepository.save(wallet);
    }
}
