package com.happytails.springserver.controller;

import com.happytails.springserver.dto.*;
import com.happytails.springserver.filter.EmployeeFilter;
import com.happytails.springserver.models.Order;
import com.happytails.springserver.models.Pet;
import com.happytails.springserver.service.*;
import com.maxmind.geoip2.exception.GeoIp2Exception;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import java.util.Set;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/customer")
public class ClientController {
    private final EmployeeService employeeService;
    private final CustomerService customerService;
    private final PetService petService;
    private final OrderService orderService;
    private final JwtService jwtService;

    @GetMapping("/employee")
    public List<EmployeeDTO> getAllEmployees() {
        return employeeService.getAllEmployees();
    }

    @GetMapping("/employee/filter")
    public List<EmployeeDTO> getEmployeesByFilter(@RequestBody EmployeeFilter employeeFilter, HttpServletRequest request) throws IOException, GeoIp2Exception {
        return employeeService.getEmployeesByFilter(employeeFilter);
    }

    @GetMapping("/cities")
    public List<String> getAllEmployeeCities() {
        return customerService.getAllCities();
    }

    @PutMapping("/employee/rate")
    public EmployeeDTO rateEmployee(@Valid @RequestBody RatingDTO ratingDTO) {
        return employeeService.rateEmployee(ratingDTO);
    }

    @PostMapping("/pet")
    public PetDTO addPet(@Valid @RequestBody PetDTO petDTO) {
        return petService.savePet(petDTO);
    }

    @PutMapping("/pet")
    public PetDTO updatePet(@Valid @RequestBody PetDTO petDTO) {
        return petService.savePet(petDTO);
    }

    @DeleteMapping("/pet")
    public void deletePet(@Valid @RequestBody PetDTO petDTO) {
        petService.deletePet(petDTO);
    }

    @GetMapping("/pet")
    public List<PetDTO> getAllPets(HttpServletRequest request) {
        String jwt = request.getHeader("Authorization").substring(7);
        String username = jwtService.extractUsername(jwt);
        return petService.getAllPets(username);
    }

    @PostMapping("/pet/photo")
    public PetDTO uploadPetPhoto(@RequestBody MultipartFile photo, @RequestParam("pet_id") Long petId) throws IOException {
        return petService.uploadPetPhoto(photo, petId);
    }

    @PostMapping("/photo")
    public CustomerDTO uploadCustomerPhoto(@RequestBody MultipartFile photo, @RequestParam("customer_id") Long customerId) throws IOException {
        return customerService.uploadCustomerPhoto(photo, customerId);
    }

    @PostMapping("/order")
    public OrderDTO createOrder(@Valid @RequestBody OrderDTO orderDTO) {
        return orderService.createOrder(orderDTO);
    }

    @GetMapping("/order")
    public List<OrderDTO> getAllOrders(HttpServletRequest request) {
        String jwt = request.getHeader("Authorization").substring(7);
        String username = jwtService.extractUsername(jwt);
        return orderService.getAllOrders(username);
    }

    @PutMapping("/order")
    public OrderDTO updateOrder(@Valid @RequestBody OrderDTO orderDTO) {
        return orderService.updateOrder(orderDTO);
    }

    @PutMapping("/order/cancel")
    public OrderDTO cancelOrder(@Valid @RequestBody OrderDTO orderDTO) {
        return orderService.cancelOrder(orderDTO);
    }

    @GetMapping
    public CustomerDTO getCustomerInfo(HttpServletRequest request) {
        String jwt = request.getHeader("Authorization").substring(7);
        String username = jwtService.extractUsername(jwt);
        return customerService.getCustomerInfo(username);
    }

    @PutMapping
    public CustomerDTO updateCustomer(@RequestBody CustomerDTO customerDTO) {
        return customerService.updateCustomer(customerDTO);
    }
}
