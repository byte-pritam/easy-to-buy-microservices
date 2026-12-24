package com.easytobuy.customer.service;

import com.easytobuy.customer.dto.request.CustomerCreateRequest;
import com.easytobuy.customer.dto.response.CustomerResponse;

import java.util.List;

public interface CustomerService {
    public CustomerResponse saveCustomer(CustomerCreateRequest customerCreateRequest);
    public CustomerResponse findCustomerById(Long customerId);
    public List<CustomerResponse> getAllCustomers();
    public CustomerResponse updateCustomer(CustomerCreateRequest requestDTO, Long customerId);
    public CustomerResponse deleteCustomer(Long customerId);
}
