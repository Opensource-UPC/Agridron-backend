package pe.com.agridron.iam.application.internal.queryservices;

import pe.com.agridron.iam.application.queryservices.UserQueryService;
import pe.com.agridron.iam.domain.model.aggregates.User;
import pe.com.agridron.iam.domain.model.queries.GetAllUsersQuery;
import pe.com.agridron.iam.domain.model.queries.GetUserByIdQuery;
import pe.com.agridron.iam.domain.model.queries.GetUserByUsernameQuery;
import pe.com.agridron.iam.domain.repositories.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Application service that resolves IAM user read queries.
 */
@Service
public class UserQueryServiceImpl implements UserQueryService {
    private final UserRepository userRepository;

    public UserQueryServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> handle(GetAllUsersQuery query) {
        return userRepository.findAll();
    }

    @Override
    public Optional<User> handle(GetUserByIdQuery query) {
        return userRepository.findById(query.userId());
    }

    @Override
    public Optional<User> handle(GetUserByUsernameQuery query) {
        return userRepository.findByUsername(query.username());
    }
}
