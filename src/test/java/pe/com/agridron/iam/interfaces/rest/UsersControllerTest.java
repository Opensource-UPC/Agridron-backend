package pe.com.agridron.iam.interfaces.rest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import pe.com.agridron.iam.application.commandservices.UserCommandService;
import pe.com.agridron.iam.application.queryservices.UserQueryService;
import pe.com.agridron.iam.domain.model.aggregates.User;
import pe.com.agridron.iam.domain.model.commands.SignUpCommand;
import pe.com.agridron.iam.domain.model.entities.Role;
import pe.com.agridron.iam.domain.model.queries.GetUserByIdQuery;
import pe.com.agridron.iam.domain.model.valueobjects.Roles;
import pe.com.agridron.iam.interfaces.rest.resources.SignUpResource;
import pe.com.agridron.iam.interfaces.rest.resources.UserResource;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsersControllerTest {

    @Mock
    private UserQueryService userQueryService;

    @Mock
    private UserCommandService userCommandService;

    private UsersController usersController;

    @BeforeEach
    void setUp() {
        usersController = new UsersController(userQueryService, userCommandService);
    }

    @Test
    void createUserReturnsCreatedWithoutPassword() {
        when(userCommandService.handle(any(SignUpCommand.class))).thenReturn(Result.success(farmerUser()));

        var resource = new SignUpResource(
                "juan.perez",
                "juan.perez@agridron.pe",
                "SecurePass123!",
                List.of("ROLE_FARMER"));
        var response = usersController.createUser(resource);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        var body = (UserResource) response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.id()).isEqualTo(5L);
        assertThat(body.email()).isEqualTo("juan.perez@agridron.pe");
        assertThat(body.roles()).isEqualTo(List.of("ROLE_FARMER"));
    }

    @Test
    void createUserReturnsConflictWhenUsernameAlreadyExists() {
        when(userCommandService.handle(any(SignUpCommand.class)))
                .thenReturn(Result.failure(ApplicationError.conflict("User", "Username already exists")));

        var resource = new SignUpResource(
                "juan.perez",
                "juan.perez@agridron.pe",
                "SecurePass123!",
                List.of("ROLE_FARMER"));
        var response = usersController.createUser(resource);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        var problem = (ProblemDetail) response.getBody();
        assertThat(problem).isNotNull();
        assertThat(problem.getStatus()).isEqualTo(409);
    }

    @Test
    void getUserByIdReturnsUserWhenItExists() {
        when(userQueryService.handle(any(GetUserByIdQuery.class))).thenReturn(Optional.of(farmerUser()));

        var response = usersController.getUserById(5L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().username()).isEqualTo("juan.perez");
    }

    @Test
    void getUserByIdReturnsNotFoundWhenUserDoesNotExist() {
        when(userQueryService.handle(any(GetUserByIdQuery.class))).thenReturn(Optional.empty());

        var response = usersController.getUserById(99L);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    private User farmerUser() {
        var farmerRole = new Role(1L, Roles.ROLE_FARMER);
        return User.reconstitute(5L, "juan.perez", "juan.perez@agridron.pe", "hashed", Set.of(farmerRole));
    }
}
