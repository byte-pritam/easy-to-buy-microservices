package com.easytobuy.customer.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.easytobuy.customer.dto.request.CustomerCreateRequest;
import com.easytobuy.customer.dto.response.CustomerResponse;
import com.easytobuy.customer.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Customers")
@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private CustomerService customerService;

    @Autowired
    public CustomerController(CustomerService customerService){
        this.customerService=customerService;
    }

    @Operation(summary = "Create a customer")
    @PostMapping()
    public ResponseEntity<CustomerResponse> saveCustomer(@Valid @RequestBody CustomerCreateRequest requestDTO){

       CustomerResponse responseDTO= customerService.saveCustomer(requestDTO);
       return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @Operation(summary = "Get a customer")
    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> findCustomerById(@PathVariable Long customerId){
        return ResponseEntity.status(HttpStatus.OK).body(customerService.findCustomerById(customerId));
    }

    @Operation(summary = "List customers")
    @GetMapping()
    public ResponseEntity<List<CustomerResponse>> getAllCustomer(){
        return ResponseEntity.status(HttpStatus.OK).body(customerService.getAllCustomers());
    }

    @Operation(summary = "Update a customer")
    @PutMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> updateCustomer(@Valid @RequestBody CustomerCreateRequest customerCreateRequest,
                                                           @PathVariable Long customerId
                                                              ){
        return ResponseEntity.status(HttpStatus.OK).body( customerService.updateCustomer(customerCreateRequest,customerId));
    }

    @Operation(summary = "Delete a customer")
    @DeleteMapping("/{customerId}")
    public ResponseEntity<CustomerResponse> deleteCustomer(@PathVariable Long customerId){
        CustomerResponse responseDTO = customerService.deleteCustomer(customerId);
        return ResponseEntity.status(HttpStatus.OK).body(responseDTO );
    }
}
