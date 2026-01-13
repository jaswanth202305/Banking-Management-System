package com.banking.system.service;

import com.banking.system.model.Customer;
import com.banking.system.repository.CustomerRepository;
import com.banking.system.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    @Autowired
    private CustomerRepository customerRepository;

    public Customer createCustomer(Customer customer) {
        // Here you could add more validation (e.g. check duplicate email)
        customerRepository.save(customer);
        return customer; // Simplification: assume success and return input or re-fetch
    }

    public Customer getCustomerById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with id: " + id));
    }

    public java.util.List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
}
