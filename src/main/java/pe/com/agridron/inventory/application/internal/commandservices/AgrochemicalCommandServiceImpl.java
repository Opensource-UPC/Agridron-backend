package pe.com.agridron.inventory.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.agridron.inventory.application.commandservices.AgrochemicalCommandService;
import pe.com.agridron.inventory.application.internal.time.BusinessDate;
import pe.com.agridron.inventory.domain.model.aggregates.Agrochemical;
import pe.com.agridron.inventory.domain.model.commands.CreateAgrochemicalCommand;
import pe.com.agridron.inventory.domain.model.commands.DeleteAgrochemicalCommand;
import pe.com.agridron.inventory.domain.model.commands.UpdateAgrochemicalCommand;
import pe.com.agridron.inventory.domain.repositories.AgrochemicalRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

/**
 * Implementation of the use cases that modify agrochemical products.
 *
 * <p>Errors use the {@code Supply} resource, which is the code reserved for Inventory in
 * {@code backend-conventions.md} ({@code SUPPLY_NOT_FOUND}).</p>
 */
@Service
public class AgrochemicalCommandServiceImpl implements AgrochemicalCommandService {

    private static final String SUPPLY = "Supply";

    private final AgrochemicalRepository agrochemicalRepository;

    public AgrochemicalCommandServiceImpl(AgrochemicalRepository agrochemicalRepository) {
        this.agrochemicalRepository = agrochemicalRepository;
    }

    /**
     * Registers an agrochemical product (DR-003).
     * Missing data or an expiration date in the past -> 400 VALIDATION_ERROR.
     */
    @Override
    @Transactional
    public Result<Agrochemical, ApplicationError> handle(CreateAgrochemicalCommand command) {
        Agrochemical agrochemical;
        try {
            agrochemical = Agrochemical.register(
                    command.name(),
                    command.type(),
                    command.activeIngredient(),
                    command.recommendedDoseLitersPerHa(),
                    command.stockLiters(),
                    command.minimumStockLiters(),
                    command.expirationDate(),
                    BusinessDate.today());
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("agrochemical", ex.getMessage()));
        }

        return Result.success(agrochemicalRepository.save(agrochemical));
    }

    /**
     * Updates an agrochemical product. Invalid data -> 400 VALIDATION_ERROR.
     */
    @Override
    @Transactional
    public Result<Agrochemical, ApplicationError> handle(UpdateAgrochemicalCommand command) {
        var agrochemical = agrochemicalRepository.findById(command.agrochemicalId());
        if (agrochemical.isEmpty()) {
            return Result.failure(supplyNotFound(command.agrochemicalId()));
        }

        try {
            agrochemical.get().updateDetails(
                    command.name(),
                    command.type(),
                    command.activeIngredient(),
                    command.recommendedDoseLitersPerHa(),
                    command.stockLiters(),
                    command.minimumStockLiters(),
                    command.expirationDate(),
                    BusinessDate.today());
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("agrochemical", ex.getMessage()));
        }

        return Result.success(agrochemicalRepository.save(agrochemical.get()));
    }

    /**
     * Deletes an agrochemical product.
     */
    @Override
    @Transactional
    public Result<Long, ApplicationError> handle(DeleteAgrochemicalCommand command) {
        if (!agrochemicalRepository.existsById(command.agrochemicalId())) {
            return Result.failure(supplyNotFound(command.agrochemicalId()));
        }

        agrochemicalRepository.deleteById(command.agrochemicalId());
        return Result.success(command.agrochemicalId());
    }

    private ApplicationError supplyNotFound(Long agrochemicalId) {
        return ApplicationError.notFound(SUPPLY, String.valueOf(agrochemicalId));
    }
}
