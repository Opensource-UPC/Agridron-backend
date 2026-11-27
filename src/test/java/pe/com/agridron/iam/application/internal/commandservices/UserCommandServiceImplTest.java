package pe.com.agridron.iam.application.internal.commandservices;

import org.apache.commons.lang3.tuple.ImmutablePair;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.agridron.iam.application.internal.outboundservices.hashing.HashingService;
import pe.com.agridron.iam.application.internal.outboundservices.tokens.TokenService;
import pe.com.agridron.iam.domain.model.aggregates.User;
import pe.com.agridron.iam.domain.model.commands.SignInCommand;
import pe.com.agridron.iam.domain.model.commands.SignUpCommand;
import pe.com.agridron.iam.domain.model.entities.Role;
import pe.com.agridron.iam.domain.model.valueobjects.Roles;
import pe.com.agridron.iam.domain.repositories.RoleRepository;
import pe.com.agridron.iam.domain.repositories.UserRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserCommandServiceImplTest {

    private static final String USERNAME = "juan.perez";
    private static final String EMAIL = "juan.perez@agridron.pe";
    private static final String RAW_PASSWORD = "SecurePass123!";
    private static final String HASHED_PASSWORD = "$2a$10$hashedPassword";

    @Mock
    private UserRepository userRepository;

    @Mock
    private HashingService hashingService;

    @Mock
    private TokenService tokenService;

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private UserCommandServiceImpl service;

    @Test
    void signInReturnsUserAndTokenWhenCredentialsAreValid() {
        var storedUser = farmerUser();
        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(storedUser));
        when(hashingService.matches(RAW_PASSWORD, HASHED_PASSWORD)).thenReturn(true);
        when(tokenService.generateToken(USERNAME)).thenReturn("jwt-token");

        var result = service.handle(new SignInCommand(USERNAME, RAW_PASSWORD));

        assertThat(result.isSuccess()).isTrue();
        ImmutablePair<User, String> authenticatedUser = result.toOptional().orElseThrow();
        assertThat(authenticatedUser.getLeft().getId()).isEqualTo(5L);
        assertThat(authenticatedUser.getRight()).isEqualTo("jwt-token");
    }

    @Test
    void signInFailsWithInvalidCredentialsWhenUserDoesNotExist() {
        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.empty());

        var result = service.handle(new SignInCommand(USERNAME, RAW_PASSWORD));

        assertThat(errorCodeOf(result)).isEqualTo("INVALID_CREDENTIALS");
        verify(tokenService, never()).generateToken(any());
    }

    @Test
    void signInFailsWithInvalidCredentialsWhenPasswordDoesNotMatch() {
        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(farmerUser()));
        when(hashingService.matches("WrongPass123!", HASHED_PASSWORD)).thenReturn(false);

        var result = service.handle(new SignInCommand(USERNAME, "WrongPass123!"));

        assertThat(errorCodeOf(result)).isEqualTo("INVALID_CREDENTIALS");
        verify(tokenService, never()).generateToken(any());
    }

    @Test
    void signUpCreatesUserWithEncodedPasswordAndRegisteredRole() {
        var farmerRole = new Role(1L, Roles.ROLE_FARMER);
        when(userRepository.existsByUsername(USERNAME)).thenReturn(false);
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(roleRepository.findByName(Roles.ROLE_FARMER)).thenReturn(Optional.of(farmerRole));
        when(hashingService.encode(RAW_PASSWORD)).thenReturn(HASHED_PASSWORD);
        when(userRepository.findByUsername(USERNAME)).thenReturn(Optional.of(farmerUser()));

        var command = new SignUpCommand(USERNAME, EMAIL, RAW_PASSWORD, List.of(new Role(Roles.ROLE_FARMER)));
        var result = service.handle(command);

        assertThat(result.isSuccess()).isTrue();
        var savedUserCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(savedUserCaptor.capture());
        var savedUser = savedUserCaptor.getValue();
        assertThat(savedUser.getEmail()).isEqualTo(EMAIL);
        assertThat(savedUser.getPassword()).isEqualTo(HASHED_PASSWORD);
        assertThat(savedUser.getRoles()).containsExactly(farmerRole);
    }

    @Test
    void signUpFailsWhenUsernameAlreadyExists() {
        when(userRepository.existsByUsername(USERNAME)).thenReturn(true);

        var command = new SignUpCommand(USERNAME, EMAIL, RAW_PASSWORD, List.of(new Role(Roles.ROLE_FARMER)));
        var result = service.handle(command);

        assertThat(errorCodeOf(result)).isEqualTo("USER_CONFLICT");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void signUpFailsWhenEmailAlreadyExists() {
        when(userRepository.existsByUsername(USERNAME)).thenReturn(false);
        when(userRepository.existsByEmail(EMAIL)).thenReturn(true);

        var command = new SignUpCommand(USERNAME, EMAIL, RAW_PASSWORD, List.of(new Role(Roles.ROLE_FARMER)));
        var result = service.handle(command);

        assertThat(errorCodeOf(result)).isEqualTo("USER_CONFLICT");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void signUpFailsWhenNoRoleIsProvided() {
        when(userRepository.existsByUsername(USERNAME)).thenReturn(false);
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);

        var command = new SignUpCommand(USERNAME, EMAIL, RAW_PASSWORD, List.of());
        var result = service.handle(command);

        assertThat(errorCodeOf(result)).isEqualTo("VALIDATION_ERROR");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void signUpFailsWhenRoleIsNotRegistered() {
        when(userRepository.existsByUsername(USERNAME)).thenReturn(false);
        when(userRepository.existsByEmail(EMAIL)).thenReturn(false);
        when(roleRepository.findByName(Roles.ROLE_OPERATOR)).thenReturn(Optional.empty());

        var command = new SignUpCommand(USERNAME, EMAIL, RAW_PASSWORD, List.of(new Role(Roles.ROLE_OPERATOR)));
        var result = service.handle(command);

        assertThat(errorCodeOf(result)).isEqualTo("ROLE_NOT_FOUND");
        verify(userRepository, never()).save(any(User.class));
    }

    private User farmerUser() {
        var farmerRole = new Role(1L, Roles.ROLE_FARMER);
        return User.reconstitute(5L, USERNAME, EMAIL, HASHED_PASSWORD, Set.of(farmerRole));
    }

    private String errorCodeOf(Result<?, ApplicationError> result) {
        if (result instanceof Result.Failure<?, ApplicationError> failure) {
            return failure.error().code();
        }
        return null;
    }
}
