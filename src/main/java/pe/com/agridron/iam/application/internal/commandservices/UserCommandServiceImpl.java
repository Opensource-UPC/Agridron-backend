package pe.com.agridron.iam.application.internal.commandservices;

import pe.com.agridron.iam.application.commandservices.UserCommandService;
import pe.com.agridron.iam.application.internal.outboundservices.hashing.HashingService;
import pe.com.agridron.iam.application.internal.outboundservices.tokens.TokenService;
import pe.com.agridron.iam.domain.model.aggregates.User;
import pe.com.agridron.iam.domain.model.commands.SignInCommand;
import pe.com.agridron.iam.domain.model.commands.SignUpCommand;
import pe.com.agridron.iam.domain.repositories.RoleRepository;
import pe.com.agridron.iam.domain.repositories.UserRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.stereotype.Service;

/**
 * User command service implementation.
 */
@Service
public class UserCommandServiceImpl implements UserCommandService {

    private final UserRepository userRepository;
    private final HashingService hashingService;
    private final TokenService tokenService;
    private final RoleRepository roleRepository;

    public UserCommandServiceImpl(
            UserRepository userRepository,
            HashingService hashingService,
            TokenService tokenService,
            RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.hashingService = hashingService;
        this.tokenService = tokenService;
        this.roleRepository = roleRepository;
    }

    @Override
    public Result<ImmutablePair<User, String>, ApplicationError> handle(SignInCommand command) {
        var user = userRepository.findByUsername(command.username());
        if (user.isEmpty()) {
            return Result.failure(ApplicationError.invalidCredentials("Invalid username or password"));
        }
        if (!hashingService.matches(command.password(), user.get().getPassword())) {
            return Result.failure(ApplicationError.invalidCredentials("Invalid username or password"));
        }
        var token = tokenService.generateToken(user.get().getUsername());
        return Result.success(ImmutablePair.of(user.get(), token));
    }

    @Override
    public Result<User, ApplicationError> handle(SignUpCommand command) {
        if (userRepository.existsByUsername(command.username())) {
            return Result.failure(ApplicationError.conflict("User", "Username already exists"));
        }
        if (userRepository.existsByEmail(command.email())) {
            return Result.failure(ApplicationError.conflict("User", "Email already exists"));
        }
        if (command.roles() == null || command.roles().isEmpty()) {
            return Result.failure(ApplicationError.validationError("roles", "At least one role is required"));
        }
        var roles = command.roles().stream()
                .map(role -> roleRepository.findByName(role.getName()))
                .toList();

        if (roles.stream().anyMatch(java.util.Optional::isEmpty)) {
            return Result.failure(ApplicationError.notFound("Role", "one or more role names"));
        }

        var resolvedRoles = roles.stream()
                .map(java.util.Optional::get)
                .toList();

        var user = new User(
                command.username(),
                command.email(),
                hashingService.encode(command.password()),
                resolvedRoles);
        userRepository.save(user);
        return userRepository.findByUsername(command.username())
                .<Result<User, ApplicationError>>map(Result::success)
                .orElseGet(() -> Result.failure(
                        ApplicationError.unexpected("sign-up", "Created user could not be reloaded")));
    }
}
