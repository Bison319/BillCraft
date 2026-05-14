package com.billcraft.service;

import com.billcraft.domain.entity.Customer;
import com.billcraft.dto.CustomerRequest;
import com.billcraft.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public Customer create(CustomerRequest req) {
        if (customerRepository.existsByMobileNumber(req.getMobileNumber()))
            throw new IllegalArgumentException("Mobile number already registered");
        Customer c = Customer.builder()
                .customerName(req.getCustomerName())
                .mobileNumber(req.getMobileNumber())
                .email(req.getEmail())
                .address(req.getAddress())
                .gstNumber(req.getGstNumber())
                .active(true)
                .build();
        return customerRepository.save(c);
    }

    public Customer getById(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found: " + id));
    }

    public Customer getByMobile(String mobile) {
        return customerRepository.findByMobileNumber(mobile)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found with mobile: " + mobile));
    }

    public Page<Customer> search(String name, String mobile, Pageable pageable) {
        return customerRepository.search(name, mobile, pageable);
    }

    public List<Customer> getAll() {
        return customerRepository.findAll();
    }

    public Customer update(Long id, CustomerRequest req) {
        Customer c = getById(id);
        c.setCustomerName(req.getCustomerName());
        c.setMobileNumber(req.getMobileNumber());
        c.setEmail(req.getEmail());
        c.setAddress(req.getAddress());
        c.setGstNumber(req.getGstNumber());
        return customerRepository.save(c);
    }

    public void delete(Long id) {
        Customer c = getById(id);
        c.setActive(false);
        customerRepository.save(c);
    }
}
