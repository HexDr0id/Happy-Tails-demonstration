package com.happytails.springserver.service;

import com.happytails.springserver.dto.CustomerDTO;
import com.happytails.springserver.dto.EmployeeDTO;
import com.happytails.springserver.record.ConfirmForm;
import com.happytails.springserver.validation.WrongConfirmCodeException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring5.SpringTemplateEngine;

import javax.mail.MessagingException;
import javax.mail.internet.MimeMessage;
import java.util.Map;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class EmailService {
    private final CacheManager cacheManager;
    private final JavaMailSender javaMailSender;
    private final SpringTemplateEngine springTemplateEngine;
    private final CustomerService customerService;
    private final EmployeeService employeeService;

    @Value("${spring.mail.username}")
    private String from;
    @Cacheable(value = "customers", key = "#uuid")
    public CustomerDTO cacheCustomer(CustomerDTO customerDTO, String uuid, String code) throws MessagingException {
        sendConfirmEmail(code, customerDTO.getEmail());
        return customerDTO;
    }

    @Cacheable(value = "employees", key = "#uuid")
    public EmployeeDTO cacheEmployee(EmployeeDTO employeeDTO, String uuid, String code) throws MessagingException {
        sendConfirmEmail(code, employeeDTO.getEmail());
        return employeeDTO;
    }

    @CachePut(value = "codes", key = "#uuid")
    public String generateConfirmCode(String uuid) {
        var rand = new Random();
        var builder = new StringBuilder();
        for (int i = 0; i < 6; i++)
            builder.append(rand.nextInt(0, 10));
        System.out.println(uuid);
        System.out.println(builder);
        return builder.toString();
    }

    public void sendConfirmEmail(String code, String to) throws MessagingException {
        MimeMessage mimeMessage = javaMailSender.createMimeMessage();
        MimeMessageHelper messageHelper = new MimeMessageHelper(mimeMessage, true);
        messageHelper.setFrom(from);
        messageHelper.setTo(to);
        messageHelper.setSubject("Подтверждение почты");
        Context context = new Context();
        context.setVariable("code", code);
        String html = springTemplateEngine.process("confirm_page.html", context);
        messageHelper.setText(html, true);
        javaMailSender.send(mimeMessage);
    }

    public CustomerDTO confirmCustomerEmail(ConfirmForm confirmForm) throws WrongConfirmCodeException {
        CustomerDTO customerDTO;
        String cashCode;
        String uuid = confirmForm.uuid();
        String code = confirmForm.code();
        try {
            customerDTO = (CustomerDTO) cacheManager.getCache("customers").get(uuid).get();
            cashCode = cacheManager.getCache("codes").get(uuid).get().toString();
        } catch (NullPointerException e) {
            throw new NullPointerException("Код подтверждения просрочен или был использован!");
        }
        if (cashCode.equals(code)) {
            cacheManager.getCache("customers").evictIfPresent(uuid);
            cacheManager.getCache("codes").evictIfPresent(uuid);
            return customerService.save(customerDTO);
        } else throw new WrongConfirmCodeException("Неверный код подтверждения!");
    }

    public EmployeeDTO confirmEmployeeEmail(ConfirmForm confirmForm) throws WrongConfirmCodeException {
        EmployeeDTO employeeDTO;
        String cashCode;
        String uuid = confirmForm.uuid();
        String code = confirmForm.code();
        try {
            employeeDTO = (EmployeeDTO) cacheManager.getCache("employees").get(uuid).get();
            cashCode = cacheManager.getCache("codes").get(uuid).get().toString();
        } catch (NullPointerException e) {
            throw new NullPointerException("Код подтверждения просрочен или был использован!");
        }
        if (cashCode.equals(code)) {
            cacheManager.getCache("employees").evictIfPresent(uuid);
            cacheManager.getCache("codes").evictIfPresent(uuid);
            return employeeService.save(employeeDTO);
        } else throw new WrongConfirmCodeException("Неверный код подтверждения!");
    }

    public void printCache(String uuid) {
        CustomerDTO customerDTO = (CustomerDTO) cacheManager.getCache("customers").get(uuid).get();
        System.out.println("Клиент: " + customerDTO);
        String code = cacheManager.getCache("codes").get(uuid).get().toString();
        System.out.println("Код: " + code);
    }
}
