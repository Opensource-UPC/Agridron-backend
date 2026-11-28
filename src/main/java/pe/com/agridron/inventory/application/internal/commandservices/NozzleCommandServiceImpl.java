package pe.com.agridron.inventory.application.internal.commandservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.agridron.inventory.application.commandservices.NozzleCommandService;
import pe.com.agridron.inventory.domain.model.aggregates.Nozzle;
import pe.com.agridron.inventory.domain.model.commands.CreateNozzleCommand;
import pe.com.agridron.inventory.domain.model.commands.DeleteNozzleCommand;
import pe.com.agridron.inventory.domain.model.commands.UpdateNozzleCommand;
import pe.com.agridron.inventory.domain.model.valueobjects.NozzleStock;
import pe.com.agridron.inventory.domain.repositories.DroneRepository;
import pe.com.agridron.inventory.domain.repositories.NozzleRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

/**
 * Implementation of the use cases that modify nozzles.
 */
@Service
public class NozzleCommandServiceImpl implements NozzleCommandService {

    private static final String NOZZLE = "Nozzle";

    private final NozzleRepository nozzleRepository;
    private final DroneRepository droneRepository;

    public NozzleCommandServiceImpl(NozzleRepository nozzleRepository, DroneRepository droneRepository) {
        this.nozzleRepository = nozzleRepository;
        this.droneRepository = droneRepository;
    }

    /**
     * Registers a nozzle type with its initial stock (DR-004).
     * Invalid data -> 400 VALIDATION_ERROR.
     */
    @Override
    @Transactional
    public Result<Nozzle, ApplicationError> handle(CreateNozzleCommand command) {
        Nozzle nozzle;
        try {
            var stock = new NozzleStock(command.goodUnits(), command.wornUnits(), command.damagedUnits());
            nozzle = Nozzle.register(command.type(), command.diameterMm(), stock);
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("nozzle", ex.getMessage()));
        }
        return Result.success(nozzleRepository.save(nozzle));
    }

    /**
     * Updates the type, the diameter and the stock of a nozzle (DR-004).
     * Invalid data -> 400 VALIDATION_ERROR.
     */
    @Override
    @Transactional
    public Result<Nozzle, ApplicationError> handle(UpdateNozzleCommand command) {
        var nozzle = nozzleRepository.findById(command.nozzleId());
        if (nozzle.isEmpty()) {
            return Result.failure(nozzleNotFound(command.nozzleId()));
        }

        try {
            var stock = new NozzleStock(command.goodUnits(), command.wornUnits(), command.damagedUnits());
            nozzle.get().updateDetails(command.type(), command.diameterMm(), stock);
        } catch (IllegalArgumentException ex) {
            return Result.failure(ApplicationError.validationError("nozzle", ex.getMessage()));
        }

        return Result.success(nozzleRepository.save(nozzle.get()));
    }

    /**
     * Deletes a nozzle from the catalog.
     * If any drone has it installed -> 409 NOZZLE_CONFLICT.
     */
    @Override
    @Transactional
    public Result<Long, ApplicationError> handle(DeleteNozzleCommand command) {
        if (!nozzleRepository.existsById(command.nozzleId())) {
            return Result.failure(nozzleNotFound(command.nozzleId()));
        }
        if (droneRepository.existsByNozzleId(command.nozzleId())) {
            return Result.failure(ApplicationError.conflict(
                    NOZZLE,
                    "The nozzle is installed in at least one drone"));
        }

        nozzleRepository.deleteById(command.nozzleId());
        return Result.success(command.nozzleId());
    }

    private ApplicationError nozzleNotFound(Long nozzleId) {
        return ApplicationError.notFound(NOZZLE, String.valueOf(nozzleId));
    }
}
