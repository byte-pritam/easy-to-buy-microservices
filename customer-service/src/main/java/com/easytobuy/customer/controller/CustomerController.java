package com.easytobuy.customer.controller;

import com.easytobuy.customer.dto.request.CustomerCreateRequest;
import com.easytobuy.customer.dto.response.CustomerResponse;
import com.easytobuy.customer.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private CustomerService customerService;

    @Autowired
    public CustomerController(CustomerService customerService){
        this.customerService=customerService;
    }

    @PostMapping()
    public ResponseEntity<CustomerResponse> saveCustomer(@Valid @RequestBody CustomerCreateRequest requestDTO){

       CustomerResponse responseDTO= customerService.saveCustomer(requestDTO);
       return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> findCustomerById(@PathVariable Long customerId){
        return ResponseEntity.status(HttpStatus.OK).body(customerService.findCustomerById(customerId));
    }

    @GetMapping()
    public ResponseEntity<List<CustomerResponse>> getAllCustomer(){
        return ResponseEntity.status(HttpStatus.OK).body(customerService.getAllCustomers());
    }

    @PutMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> updateCustomer(@Valid @RequestBody CustomerCreateRequest customerCreateRequest,
                                                           @PathVariable Long customerId
                                                              ){
        return ResponseEntity.status(HttpStatus.OK).body( customerService.updateCustomer(customerCreateRequest,customerId));
    }

    @DeleteMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> deleteCustomer(@PathVariable Long customerId){
        CustomerResponse responseDTO = customerService.deleteCustomer(customerId);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO );
    }
}
