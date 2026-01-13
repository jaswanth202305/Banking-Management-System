package com.banking.system.repository;

import com.banking.system.model.Customer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Repository
public class CustomerRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final class CustomerRowMapper implements RowMapper<Customer> {
        @Override
        public Customer mapRow(ResultSet rs, int rowNum) throws SQLException {
            Customer customer = new Customer();
            customer.setCustomerId(rs.getLong("customer_id"));
            customer.setFullName(rs.getString("full_name"));
            customer.setEmail(rs.getString("email"));
            customer.setPhone(rs.getString("phone"));
            customer.setCreatedAt(rs.getTimestamp("created_at"));
            return customer;
        }
    }

    public int save(Customer customer) {
        String sql = "INSERT INTO customers (full_name, email, phone) VALUES (?, ?, ?)";
        return jdbcTemplate.update(sql, customer.getFullName(), customer.getEmail(), customer.getPhone());
    }

    public Optional<Customer> findById(Long id) {
        String sql = "SELECT * FROM customers WHERE customer_id = ?";
        try {
            Customer customer = jdbcTemplate.queryForObject(sql, new CustomerRowMapper(), id);
            return Optional.ofNullable(customer);
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    public java.util.List<Customer> findAll() {
        String sql = "SELECT * FROM customers";
        return jdbcTemplate.query(sql, new CustomerRowMapper());
    }
}
