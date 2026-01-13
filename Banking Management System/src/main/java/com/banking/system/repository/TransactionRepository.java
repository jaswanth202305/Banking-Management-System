package com.banking.system.repository;

import com.banking.system.model.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class TransactionRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final class TransactionRowMapper implements RowMapper<Transaction> {
        @Override
        public Transaction mapRow(ResultSet rs, int rowNum) throws SQLException {
            Transaction transaction = new Transaction();
            transaction.setTransactionId(rs.getLong("transaction_id"));
            transaction.setAccountId(rs.getLong("account_id"));
            transaction.setTransactionType(rs.getString("transaction_type"));
            transaction.setAmount(rs.getBigDecimal("amount"));
            transaction.setBalanceAfterTransaction(rs.getBigDecimal("balance_after_transaction"));
            transaction.setTransactionTime(rs.getTimestamp("transaction_time"));
            transaction.setDescription(rs.getString("description"));
            return transaction;
        }
    }

    public int save(Transaction transaction) {
        String sql = "INSERT INTO transactions (account_id, transaction_type, amount, balance_after_transaction, description) VALUES (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                transaction.getAccountId(),
                transaction.getTransactionType(),
                transaction.getAmount(),
                transaction.getBalanceAfterTransaction(),
                transaction.getDescription());
    }

    public List<Transaction> findByAccountId(Long accountId) {
        String sql = "SELECT * FROM transactions WHERE account_id = ? ORDER BY transaction_time DESC";
        return jdbcTemplate.query(sql, new TransactionRowMapper(), accountId);
    }
}
