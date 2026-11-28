package pe.com.agridron.inventory.application.commandservices;


import pe.com.agridron.inventory.domain.model.aggregates.Nozzle;
import pe.com.agridron.inventory.domain.model.commands.CreateNozzleCommand;
import pe.com.agridron.inventory.domain.model.commands.DeleteNozzleCommand;
import pe.com.agridron.inventory.domain.model.commands.UpdateNozzleCommand;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

/**
 * Use cases that modify nozzles.
 */
public interface NozzleCommandService {

    /**
     * Registers a new nozzle type with its initial stock.
     */
    Result<Nozzle, ApplicationError> handle(CreateNozzleCommand command);

    /**
     * Updates a nozzle and its warehouse stock.
     *
     * @return the updated nozzle, or an error if it does not exist or some data is invalid
     */
    Result<Nozzle, ApplicationError> handle(UpdateNozzleCommand command);

    /**
     * Deletes a nozzle from the catalog.
     *
     * @return the id of the deleted nozzle, or an error if it does not exist or is installed
     */
    Result<Long, ApplicationError> handle(DeleteNozzleCommand command);
}