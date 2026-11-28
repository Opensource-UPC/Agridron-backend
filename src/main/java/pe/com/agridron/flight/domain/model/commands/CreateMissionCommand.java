package pe.com.agridron.flight.domain.model.commands;

import java.time.Instant;

/**
 * Schedules a new flight mission.
 *
 * @param parcelId    the parcel to be sprayed
 * @param droneId     the drone assigned to the mission
 * @param nozzleId    the nozzle attached to the drone
 * @param title       a short descriptive title
 * @param description optional details
 * @param scheduledAt the planned start time (UTC)
 */
public record CreateMissionCommand(
        Long parcelId,
        Long droneId,
        Long nozzleId,
        String title,
        String description,
        Instant scheduledAt) {
}
