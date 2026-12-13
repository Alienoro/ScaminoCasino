package se.yrgo.transaction.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import se.yrgo.transaction.client.UserServiceClient;
import se.yrgo.transaction.dto.CreateWalletRequest;
import se.yrgo.transaction.exception.ResourceNotFoundException;
import se.yrgo.transaction.model.Wallet;
import se.yrgo.transaction.repository.WalletRepository;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class WalletService {

    private final WalletRepository walletRepository;
    private final UserServiceClient userServiceClient;

    @Transactional
    public Wallet createWallet(CreateWalletRequest request) {
        if (walletRepository.existsByUserId(request.userId())) {
            throw new IllegalArgumentException("Användare med id " + request.userId() + " har redan en plånbok");
        }
        userServiceClient.verifyUserExists(request.userId());

        Wallet wallet = Wallet.builder()
                .userId(request.userId())
                .balance(request.initialBalance() != null ? request.initialBalance() : BigDecimal.ZERO)
                .currency(request.currency() != null ? request.currency() : "SEK")
                .build();

        return walletRepository.save(wallet);
    }

    public List<Wallet> getAllWallets() {
        return walletRepository.findAll();
    }

    public Wallet getWalletById(Long id) {
        return walletRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plånbok med id " + id + " hittades inte"));
    }

    public Wallet getWalletByUserId(Long userId) {
        return walletRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Ingen plånbok hittades för userId " + userId));
    }

    @Transactional
    public void deleteWallet(Long id) {
        Wallet wallet = getWalletById(id);
        walletRepository.delete(wallet);
    }
}