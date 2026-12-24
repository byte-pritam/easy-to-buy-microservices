package com.easytobuy.customer.mapper;

import com.easytobuy.customer.dto.request.CustomerCreateRequest;
import com.easytobuy.customer.dto.response.CustomerResponse;
import com.easytobuy.customer.entity.Customer;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class CustomerMapper {

    // Request DTO to entity

    public Customer toEntity(CustomerCreateRequest requestDTO){
        Customer customer = new Customer();

        customer.setFirstName(requestDTO.firstName());
        customer.setLastName(requestDTO.lastName());
        customer.setEmail(requestDTO.email());
        customer.setPhoneNumber(requestDTO.phoneNumber());
        customer.setAddress(requestDTO.address());
        return customer;
    }

    // Entity to Response DTO
    public CustomerResponse toResponseDto(Customer customer){
        CustomerResponse responseDTO = new CustomerResponse(
                customer.getCustomerId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getAddress(),
                customer.getCreatedAt()
        );
        return responseDTO;
    }
    // List of Entity to List of response DTO

    public List<CustomerResponse> toListDto(List<Customer> list){
        return list.stream()
                .map(this::toResponseDto)
                .collect(Collectors.toList());
    }
}
