package pe.com.agridron.inventory.application.commandservices;


import pe.com.agridron.inventory.domain.model.aggregates.Drone;
import pe.com.agridron.inventory.domain.model.commands.ChangeDroneNozzleCommand;
import pe.com.agridron.inventory.domain.model.commands.ChangeDroneStatusCommand;
import pe.com.agridron.inventory.domain.model.commands.CreateDroneCommand;
import pe.com.agridron.inventory.domain.model.commands.DeleteDroneCommand;
import pe.com.agridron.inventory.domain.model.commands.UpdateDroneCommand;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

/**
 * Use cases that modify drones.
 */
public interface DroneCommandService {

    /**
     * Registers a drone and takes one unit of its initial nozzle.
     *
     * @return the created drone, or an error if the nozzle does not exist, has no installable
     *         units or the serial number is already registered
     */
    Result<Drone, ApplicationError> handle(CreateDroneCommand command);

    /**
     * Updates the data of a drone.
     *
     * @return the updated drone, or an error if it does not exist or some data is invalid
     */
    Result<Drone, ApplicationError> handle(UpdateDroneCommand command);

    /**
     * Changes only the operational status of a drone.
     *
     * @return the updated drone, or {@code DRONE_NOT_FOUND} if it does not exist
     */
    Result<Drone, ApplicationError> handle(ChangeDroneStatusCommand command);

    /**
     * Changes the nozzle of a drone and adjusts the stock of both nozzles (DR-004).
     *
     * @return the drone with its new nozzle, or an error if the drone is in flight or the
     *         new nozzle has no installable units
     */
    Result<Drone, ApplicationError> handle(ChangeDroneNozzleCommand command);

    /**
     * Removes a drone from the fleet and returns its nozzle to the warehouse.
     *
     * @return the id of the deleted drone, or an error if it does not exist or is in flight
     */
    Result<Long, ApplicationError> handle(DeleteDroneCommand command);
}