package com.happytails.springserver.service;

import com.happytails.springserver.dto.CustomerDTO;
import com.happytails.springserver.mapper.CustomerMapperImpl;
import com.happytails.springserver.models.Users;
import com.happytails.springserver.repository.CustomerRepository;
import com.happytails.springserver.repository.EmployeeRepository;
import com.happytails.springserver.repository.UsersRepository;
import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.exception.GeoIp2Exception;
import com.maxmind.geoip2.model.CityResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepository;
    private final UsersRepository usersRepository;
    private final EmployeeRepository employeeRepository;
    private final CustomerMapperImpl customerMapper;
    private final PasswordEncoder passwordEncoder;

    public CustomerDTO save(CustomerDTO customerDTO) {
        var customer = customerMapper.dtoToCustomer(customerDTO);
        var u = usersRepository.save(Users
                .builder()
                .username(customerDTO.getLogin())
                .password(passwordEncoder.encode(customerDTO.getPassword()))
                .roles("CLIENT")
                .build());
        customer.setUsersId(u.getId());
        return customerMapper.customerToDto(customerRepository.save(customer));
    }

    public boolean checkIsUserNotExists(String username) {
        return !usersRepository.existsByUsername(username);
    }

    public CityResponse getUserLocation(String ipAddress) throws IOException, GeoIp2Exception {
        DatabaseReader databaseReader = new DatabaseReader
                .Builder(new File("./src/main/resources/geolite/GeoLite2-City.mmdb"))
                .build();
        return databaseReader.city(InetAddress.getByName(ipAddress));
    }

    public CustomerDTO uploadCustomerPhoto(MultipartFile photo, Long customerId) throws IOException {
        var customer = customerRepository.findById(customerId).get();
        if (!photo.isEmpty()) {
            StringBuilder saveLocation = new StringBuilder(System.getProperty("user.dir"));
            saveLocation.append("/src/main/resources/uploaded/images/customers");
            var file = new File(saveLocation.toString());
            if (!file.exists()) {
                file.mkdir();
            }
            saveLocation.append("/");
            saveLocation.append(customerId);
            saveLocation.append(".");
            saveLocation.append(photo.getOriginalFilename().split("[.]")[1]);
            try {
                photo.transferTo(new File(saveLocation.toString()));
            } catch (IOException e) {
                throw new IOException(e);
            }
            customer.setPhotoPath(saveLocation.toString());
            return customerMapper.customerToDto(customerRepository.save(customer));
        }
        return customerMapper.customerToDto(customer);
    }

    public CustomerDTO getCustomerInfo(String username) {
        var customer = usersRepository.findByUsername(username).getCustomer();
        return customerMapper.customerToDto(customer);
    }

    public CustomerDTO updateCustomer(CustomerDTO customerDTO) {
        var customer = customerMapper.dtoToCustomer(customerDTO);
        return customerMapper.customerToDto(customerRepository.save(customer));
    }

    public List<String> getAllCities() {
        return employeeRepository.getAllCities();
    }
}
