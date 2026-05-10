package dev.gabriel.ControlFinance.service;

import dev.gabriel.ControlFinance.config.JWTCreator;
import dev.gabriel.ControlFinance.config.JWTObject;
import dev.gabriel.ControlFinance.dto.UserRequestDTO;
import dev.gabriel.ControlFinance.model.User;
import dev.gabriel.ControlFinance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

import static dev.gabriel.ControlFinance.config.SecurityConfig.*;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;

    public String login(UserRequestDTO dto){
        User user = userRepository.findByUsername(dto.username())
                .orElseThrow(() -> new RuntimeException("Usuário não encontrado"));

        if(!encoder.matches(dto.password(), user.getPassword())){
            throw new RuntimeException("Senha inválida");
        }

        JWTObject jwtObject = new JWTObject();
        jwtObject.setSubject(user.getUsername());
        jwtObject.setIssuedAt(new Date());
        jwtObject.setExpiration(new Date(System.currentTimeMillis() + EXPIRATION));
        jwtObject.setRoles("USER");

        return JWTCreator.create(PREFIX, KEY, jwtObject);
    }
}
