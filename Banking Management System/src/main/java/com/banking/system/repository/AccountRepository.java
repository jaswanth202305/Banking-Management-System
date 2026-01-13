package com.banking.system.repository;

import com.banking.system.model.Account;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Repository
public class AccountRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final class AccountRowMapper implements RowMapper<Account> {
        @Override
        public Account mapRow(ResultSet rs, int rowNum) throws SQLException {
            Account account = new Account();
            account.setAccountId(rs.getLong("account_id"));
            account.setCustomerId(rs.getLong("customer_id"));
            account.setAccountNumber(rs.getString("account_number"));
            account.setAccountType(rs.getString("account_type"));
            account.setBalance(rs.getBigDecimal("balance"));
            account.setStatus(rs.getString("status"));
            account.setCreatedAt(rs.getTimestamp("created_at"));
            return account;
        }
    }

    public int save(Account account) {
        String sql = "INSERT INTO accounts (customer_id, account_number, account_type, balance, status) VALUES (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql,
                account.getCustomerId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                account.getStatus());
    }

    public Optional<Account> findById(Long id) {
        String sql = "SELECT * FROM accounts WHERE account_id = ?";
        try {
            Account account = jdbcTemplate.queryForObject(sql, new AccountRowMapper(), id);
            return Optional.ofNullable(account);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public java.util.List<Account> findAll() {
        String sql = "SELECT * FROM accounts";
        return jdbcTemplate.query(sql, new AccountRowMapper());
    }

    public int updateBalance(Long accountId, BigDecimal newBalance) {
        String sql = "UPDATE accounts SET balance = ? WHERE account_id = ?";
        return jdbcTemplate.update(sql, newBalance, accountId);
    }

    public int updateStatus(Long accountId, String status) {
        String sql = "UPDATE accounts SET status = ? WHERE account_id = ?";
        return jdbcTemplate.update(sql, status, accountId);
    }

    public boolean existsByAccountNumber(String accountNumber) {
        String sql = "SELECT COUNT(*) FROM accounts WHERE account_number = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, accountNumber);
        return count != null && count > 0;
    }
}
