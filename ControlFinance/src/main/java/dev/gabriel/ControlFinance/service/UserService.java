package dev.gabriel.ControlFinance.service;

import dev.gabriel.ControlFinance.dto.UserRequestDTO;
import dev.gabriel.ControlFinance.dto.UserResponseDTO;
import dev.gabriel.ControlFinance.exception.BusinessException;
import dev.gabriel.ControlFinance.exception.ResourceNotFoundException;
import dev.gabriel.ControlFinance.model.User;
import dev.gabriel.ControlFinance.repository.UserRepository;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder; // já definido no WebSecurityConfig

    public UserResponseDTO create(UserRequestDTO dto){
        if (userRepository.existsByUsername(dto.username())){
            throw new BusinessException("Username já cadastrado");
        }

        User user = new User();
        user.setUsername(dto.username());
        user.setPassword(encoder.encode(dto.password())); // hash no JWT

        User saved = userRepository.save(user);
        return toDTO(saved);
    }

    public UserResponseDTO findById(Long id){
        User user = userRepository.findById(id).
                orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        return toDTO(user);
    }

    public UserResponseDTO findByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado"));
        return toDTO(user);
    }

    public UserResponseDTO toDTO(User user){
        return new UserResponseDTO(user.getId(), user.getUsername(), user.getCreatedAt());
    }
}
