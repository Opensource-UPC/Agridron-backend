package pe.com.agridron.inventory.application.commandservices;

import pe.com.agridron.inventory.domain.model.aggregates.Agrochemical;
import pe.com.agridron.inventory.domain.model.commands.CreateAgrochemicalCommand;
import pe.com.agridron.inventory.domain.model.commands.DeleteAgrochemicalCommand;
import pe.com.agridron.inventory.domain.model.commands.UpdateAgrochemicalCommand;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

/**
 * Use cases that modify agrochemical products.
 */
public interface AgrochemicalCommandService {

    /**
     * Registers an agrochemical product (DR-003).
     *
     * @return the created product, or {@code VALIDATION_ERROR} if data is missing or it is already expired
     */
    Result<Agrochemical, ApplicationError> handle(CreateAgrochemicalCommand command);

    /**
     * Updates an agrochemical product.
     *
     * @return the updated product, or an error if it does not exist or some data is invalid
     */
    Result<Agrochemical, ApplicationError> handle(UpdateAgrochemicalCommand command);

    /**
     * Deletes an agrochemical product.
     *
     * @return the id of the deleted product, or {@code SUPPLY_NOT_FOUND} if it does not exist
     */
    Result<Long, ApplicationError> handle(DeleteAgrochemicalCommand command);
}
