package com.banking.system.service;

import com.banking.system.model.Account;
import com.banking.system.model.Transaction;
import com.banking.system.repository.AccountRepository;
import com.banking.system.repository.TransactionRepository;
import com.banking.system.exception.AccountBlockedException;
import com.banking.system.exception.InsufficientBalanceException;
import com.banking.system.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Transactional
    public void deposit(Long accountId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive");
        }

        Account account = getActiveAccount(accountId);
        BigDecimal newBalance = account.getBalance().add(amount);

        accountRepository.updateBalance(accountId, newBalance);

        recordTransaction(accountId, "DEPOSIT", amount, newBalance, "Deposit into account");
    }

    @Transactional
    public void withdraw(Long accountId, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive");
        }

        Account account = getActiveAccount(accountId);

        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance");
        }

        BigDecimal newBalance = account.getBalance().subtract(amount);
        accountRepository.updateBalance(accountId, newBalance);

        recordTransaction(accountId, "WITHDRAW", amount, newBalance, "Withdrawal from account");
    }

    @Transactional
    public void transfer(Long fromAccountId, Long toAccountId, BigDecimal amount) {
        if (fromAccountId.equals(toAccountId)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }

        // This ensures both operations happen or neither
        withdraw(fromAccountId, amount);
        deposit(toAccountId, amount);
    }

    public List<Transaction> getTransactionHistory(Long accountId) {
        return transactionRepository.findByAccountId(accountId);
    }

    private Account getActiveAccount(Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found id: " + accountId));

        if ("BLOCKED".equalsIgnoreCase(account.getStatus())) {
            throw new AccountBlockedException("Account is blocked. Operation rejected.");
        }
        return account;
    }

    private void recordTransaction(Long accountId, String type, BigDecimal amount, BigDecimal balanceAfter,
            String desc) {
        Transaction txn = new Transaction();
        txn.setAccountId(accountId);
        txn.setTransactionType(type);
        txn.setAmount(amount);
        txn.setBalanceAfterTransaction(balanceAfter);
        txn.setDescription(desc);
        transactionRepository.save(txn);
    }
}
