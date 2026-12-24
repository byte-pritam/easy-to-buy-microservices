package com.easytobuy.customer.service.impl;

import com.easytobuy.customer.dto.request.CustomerCreateRequest;
import com.easytobuy.customer.dto.response.CustomerResponse;
import com.easytobuy.customer.entity.Customer;
import com.easytobuy.customer.exception.CustomerAlreadyExistException;
import com.easytobuy.customer.exception.CustomerNotFoundException;
import com.easytobuy.customer.mapper.CustomerMapper;
import com.easytobuy.customer.repository.CustomerRepository;
import com.easytobuy.customer.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {

    private CustomerRepository customerRepository;
    private CustomerMapper customerMapper;

    @Autowired
    public CustomerServiceImpl(CustomerRepository customerRepository,
                               CustomerMapper customerMapper){
        this.customerRepository=customerRepository;
        this.customerMapper=customerMapper;
    }

    @Override
    public CustomerResponse saveCustomer(CustomerCreateRequest customerCreateRequest) {
        if(customerRepository.existsByEmail(customerCreateRequest.email())){
            throw new CustomerAlreadyExistException("Customer email already exist : "+ customerCreateRequest.email());
        }
        Customer customer = customerMapper.toEntity(customerCreateRequest);
        return customerMapper.toResponseDto(customerRepository.save(customer));

    }

    @Override
    public CustomerResponse findCustomerById(Long customerId) {
        Customer customer= customerRepository.findById(customerId)
                .orElseThrow(()-> new CustomerNotFoundException("Customer not found with Id : "+customerId));
        return customerMapper.toResponseDto(customer);
    }

    @Override
    public List<CustomerResponse> getAllCustomers() {
        List<Customer> list = customerRepository.findAll();
        return customerMapper.toListDto(list);
    }

    @Override
    public CustomerResponse updateCustomer(CustomerCreateRequest requestDTO, Long customerId) {

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(()-> new RuntimeException("Customer not found :"+customerId));
        customer.setFirstName(requestDTO.firstName());
        customer.setLastName(requestDTO.lastName());
        customer.setEmail(requestDTO.email());
        customer.setPhoneNumber(requestDTO.phoneNumber());
        customer.setAddress(requestDTO.address());

       return customerMapper.toResponseDto(
               customerRepository.save(customer));
    }

    @Override
    @Transactional
    public CustomerResponse deleteCustomer(Long customerId) {
        Customer customer= customerRepository.findById(customerId)
                        .orElseThrow(() -> new RuntimeException("Customer not found for delete customerId :"+customerId));
      customerRepository.deleteById(customerId);
        System.out.println("deleted customer :"+ customer);
      return customerMapper.toResponseDto(customer);
    }
}
