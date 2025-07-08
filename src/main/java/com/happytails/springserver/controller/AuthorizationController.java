package com.happytails.springserver.controller;

import com.happytails.springserver.record.LoginForm;
import com.happytails.springserver.service.JwtService;
import com.maxmind.geoip2.exception.GeoIp2Exception;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Base64;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1.0/authorization")
public class AuthorizationController {
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final JwtService jwtService;

    @PostMapping
    public ResponseEntity<String> authorization(@RequestBody @Valid LoginForm loginForm) throws IOException, GeoIp2Exception {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginForm.username(),
                        loginForm.password()));
        if (auth.isAuthenticated()) {
            String token = jwtService.generateToken(userDetailsService
                    .loadUserByUsername(loginForm
                            .username()));
            return new ResponseEntity<>(token, HttpStatus.OK);
        } else return new ResponseEntity<>("Ошибка авторизации!", HttpStatus.UNAUTHORIZED);
    }
}
