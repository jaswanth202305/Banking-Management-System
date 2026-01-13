package com.banking.system.controller;

import com.banking.system.model.Account;
import com.banking.system.model.Customer;
import com.banking.system.service.AccountService;
import com.banking.system.service.CustomerService;
import com.banking.system.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class WebController {

    @Autowired
    private CustomerService customerService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionService transactionService;

    @GetMapping("/")
    public String dashboard(Model model) {
        // Calculate total balance for stats
        List<Account> accounts = accountService.getAllAccounts();
        BigDecimal totalBalance = accounts.stream()
                .map(Account::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        model.addAttribute("totalBalance", totalBalance);
        model.addAttribute("income", "5,400"); // Mock for visual
        model.addAttribute("expenses", "1,200"); // Mock for visual
        return "index";
    }

    @GetMapping("/customers")
    public String customers(Model model) {
        model.addAttribute("customers", customerService.getAllCustomers());
        return "customers";
    }

    @GetMapping("/customers/new")
    public String newCustomerForm(Model model) {
        model.addAttribute("customer", new Customer());
        return "customer-form";
    }

    @GetMapping("/accounts")
    public String accounts(Model model) {
        model.addAttribute("accounts", accountService.getAllAccounts());
        return "accounts";
    }

    @GetMapping("/accounts/new")
    public String newAccountForm(Model model) {
        model.addAttribute("account", new Account());
        model.addAttribute("customers", customerService.getAllCustomers());
        return "account-form";
    }

    @GetMapping("/transactions")
    public String transactions() {
        return "transactions";
    }

    @GetMapping("/accounts/{id}/history")
    public String accountHistory(@PathVariable Long id, Model model) {
        model.addAttribute("account", accountService.getAccountById(id));
        model.addAttribute("transactions", transactionService.getTransactionHistory(id));
        return "account-history";
    }
}
