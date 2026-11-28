package pe.com.agridron.iam.interfaces.rest;

import org.apache.commons.lang3.tuple.ImmutablePair;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import pe.com.agridron.iam.application.commandservices.UserCommandService;
import pe.com.agridron.iam.domain.model.aggregates.User;
import pe.com.agridron.iam.domain.model.commands.SignInCommand;
import pe.com.agridron.iam.domain.model.entities.Role;
import pe.com.agridron.iam.domain.model.valueobjects.Roles;
import pe.com.agridron.iam.interfaces.rest.resources.AuthenticatedUserResource;
import pe.com.agridron.iam.interfaces.rest.resources.SignInResource;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationControllerTest {

    @Mock
    private UserCommandService userCommandService;

    private AuthenticationController authenticationController;

    @BeforeEach
    void setUp() {
        authenticationController = new AuthenticationController(userCommandService);
    }

    @Test
    void signInReturnsOkWithUserRolesAndToken() {
        var farmerRole = new Role(1L, Roles.ROLE_FARMER);
        var user = User.reconstitute(5L, "juan.perez", "juan.perez@agridron.pe", "hashed", Set.of(farmerRole));
        when(userCommandService.handle(any(SignInCommand.class)))
                .thenReturn(Result.success(ImmutablePair.of(user, "jwt-token")));

        var response = authenticationController.generateToken(new SignInResource("juan.perez", "SecurePass123!"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        var body = (AuthenticatedUserResource) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.id()).isEqualTo(5L);
        assertThat(body.username()).isEqualTo("juan.perez");
        assertThat(body.roles()).isEqualTo(List.of("ROLE_FARMER"));
        assertThat(body.token()).isEqualTo("jwt-token");
    }

    @Test
    void signInReturnsUnauthorizedWhenCredentialsAreInvalid() {
        when(userCommandService.handle(any(SignInCommand.class)))
                .thenReturn(Result.failure(ApplicationError.invalidCredentials("Invalid username or password")));

        var response = authenticationController.generateToken(new SignInResource("juan.perez", "WrongPass123!"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        var problem = (ProblemDetail) response.getBody();
        assertThat(problem).isNotNull();
        assertThat(problem.getStatus()).isEqualTo(401);
    }
}
