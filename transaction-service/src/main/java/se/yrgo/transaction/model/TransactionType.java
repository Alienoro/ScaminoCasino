package se.yrgo.transaction.model;

public enum TransactionType {
    DEPOSIT,    // Insättning av pengar
    WITHDRAWAL, // Uttag av pengar
    BET,        // Insats i spel (från game-service)
    WIN         // Vinst i spel (från game-service)
}