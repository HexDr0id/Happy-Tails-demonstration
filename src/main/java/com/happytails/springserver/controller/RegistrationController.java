package com.happytails.springserver.controller;

import com.happytails.springserver.dto.CustomerDTO;
import com.happytails.springserver.dto.EmployeeDTO;
import com.happytails.springserver.record.ConfirmForm;
import com.happytails.springserver.service.CustomerService;
import com.happytails.springserver.service.EmailService;
import com.happytails.springserver.validation.UserAlreadyExsistException;
import com.happytails.springserver.validation.WrongConfirmCodeException;
import com.maxmind.geoip2.exception.GeoIp2Exception;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.mail.MessagingException;
import javax.validation.Valid;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/registration")
public class RegistrationController {
    private final CustomerService customerService;
    private final CacheManager cacheManager;
    private final EmailService emailService;

    @PostMapping("/employee")
    public ResponseEntity<ConfirmForm> createEmployee(@Valid
                                                      @RequestBody
                                                      EmployeeDTO employeeDTO) throws UserAlreadyExsistException, MessagingException {
        if (customerService.checkIsUserNotExists(employeeDTO.getLogin())) {
            String uuid = UUID.randomUUID().toString();
            String code = emailService.generateConfirmCode(uuid);
            emailService.cacheEmployee(employeeDTO, uuid, code);
            var confirmForm = ConfirmForm
                    .builder()
                    .uuid(uuid)
                    .build();
            return new ResponseEntity<>(confirmForm, HttpStatus.OK);
        } else throw new UserAlreadyExsistException(
                String.format("Пользователь с логином %s уже существует.",
                        employeeDTO.getLogin()));
    }

    @PostMapping("/customer")
    public ResponseEntity<ConfirmForm> createCustomer(@Valid
                                                      @RequestBody
                                                      CustomerDTO customerDTO) throws UserAlreadyExsistException, MessagingException {
        if (customerService.checkIsUserNotExists(customerDTO.getLogin())) {
            String uuid = UUID.randomUUID().toString();
            String code = emailService.generateConfirmCode(uuid);
            emailService.cacheCustomer(customerDTO, uuid, code);
            var confirmForm = ConfirmForm
                    .builder()
                    .uuid(uuid)
                    .build();
            return new ResponseEntity<>(confirmForm, HttpStatus.OK);
        } else throw new UserAlreadyExsistException(
                String.format("Пользователь с логином %s уже существует.",
                        customerDTO.getLogin()));
    }

    @PostMapping("/customer/confirm")
    public CustomerDTO confirmCustomerEmail(@Valid
                                            @RequestBody
                                            ConfirmForm confirmForm) throws WrongConfirmCodeException {
        return emailService.confirmCustomerEmail(confirmForm);
    }

    @PostMapping("/employee/confirm")
    public EmployeeDTO confirmEmployeeEmail(@Valid
                                            @RequestBody
                                            ConfirmForm confirmForm) throws WrongConfirmCodeException {
        return emailService.confirmEmployeeEmail(confirmForm);
    }

    @PostMapping("/refresh")
    public void refreshConfirmCode(@RequestBody ConfirmForm confirmForm) throws MessagingException {
        String uuid = confirmForm.uuid();
        String cacheName = confirmForm.cacheName();
        if (cacheManager.getCache("codes").get(uuid) != null) {
            String code = emailService.generateConfirmCode(uuid);
            if (cacheName.equals("customers")) {
                var customerDTO = (CustomerDTO) cacheManager.getCache(cacheName).get(uuid).get();
                emailService.sendConfirmEmail(code, customerDTO.getEmail());
            }
            else if(cacheName.equals("employees")) {
                var employeeDTO = (EmployeeDTO) cacheManager.getCache(cacheName).get(uuid).get();
                emailService.sendConfirmEmail(code, employeeDTO.getEmail());
            }
        }
    }

    @GetMapping
    public void getCache(@RequestParam String uuid) {
        emailService.printCache(uuid);
    }

    @PostMapping("/location")
    @ResponseStatus(HttpStatus.OK)
    public CustomerDTO getLocation(@RequestBody CustomerDTO customerDTO) throws IOException, GeoIp2Exception {
        var response = customerService.getUserLocation(customerDTO.getAddressWalk());
        return CustomerDTO
                .builder()
                .addressWalk(response
                        .getCity()
                        .getNames()
                        .get("ru"))
                .build();
    }
}
