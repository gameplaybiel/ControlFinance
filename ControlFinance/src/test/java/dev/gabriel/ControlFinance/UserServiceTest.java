package dev.gabriel.ControlFinance;

import dev.gabriel.ControlFinance.dto.UserRequestDTO;
import dev.gabriel.ControlFinance.dto.UserResponseDTO;
import dev.gabriel.ControlFinance.exception.BusinessException;
import dev.gabriel.ControlFinance.model.User;
import dev.gabriel.ControlFinance.repository.UserRepository;
import dev.gabriel.ControlFinance.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private BCryptPasswordEncoder encoder;

    @InjectMocks
    private UserService userService;

    @Test
    void deveLancarExcecaoQuandoUsernameJaExiste(){
        when(userRepository.existsByUsername("gabriel")).thenReturn(true);

        assertThatThrownBy(() -> userService.create(new UserRequestDTO("gabriel", "123")))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Username já cadastrado");
    }

    @Test
    void deveCriarUsuarioComSucesso(){
        when(userRepository.existsByUsername("gabriel")).thenReturn(false);
        when(encoder.encode("123")).thenReturn("hashed");

        User userSaved = new User();
        userSaved.setId(1L);
        userSaved.setUsername("gabriel");
        userSaved.setPassword("hashed");

        when(userRepository.save(any(User.class))).thenReturn(userSaved);

        UserResponseDTO response =  userService.create(new UserRequestDTO("gabriel", "123"));

        assertThat(response.username()).isEqualTo("gabriel");
        assertThat(response.id()).isEqualTo(1L);
    }
}
