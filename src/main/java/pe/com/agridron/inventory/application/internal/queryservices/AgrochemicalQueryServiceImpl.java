package pe.com.agridron.inventory.application.internal.queryservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.agridron.inventory.application.queryservices.AgrochemicalQueryService;
import pe.com.agridron.inventory.domain.model.aggregates.Agrochemical;
import pe.com.agridron.inventory.domain.model.queries.GetAgrochemicalByIdQuery;
import pe.com.agridron.inventory.domain.model.queries.GetAllAgrochemicalsQuery;
import pe.com.agridron.inventory.domain.repositories.AgrochemicalRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import java.util.List;

/**
 * Implementation of the queries for agrochemical products.
 */
@Service
@Transactional(readOnly = true)
public class AgrochemicalQueryServiceImpl implements AgrochemicalQueryService {

    private final AgrochemicalRepository agrochemicalRepository;

    public AgrochemicalQueryServiceImpl(AgrochemicalRepository agrochemicalRepository) {
        this.agrochemicalRepository = agrochemicalRepository;
    }

    @Override
    public Result<Agrochemical, ApplicationError> handle(GetAgrochemicalByIdQuery query) {
        var agrochemical = agrochemicalRepository.findById(query.agrochemicalId());
        if (agrochemical.isEmpty()) {
            return Result.failure(ApplicationError.notFound(
                    "Supply",
                    String.valueOf(query.agrochemicalId())));
        }
        return Result.success(agrochemical.get());
    }

    @Override
    public List<Agrochemical> handle(GetAllAgrochemicalsQuery query) {
        return agrochemicalRepository.findAll();
    }
}
