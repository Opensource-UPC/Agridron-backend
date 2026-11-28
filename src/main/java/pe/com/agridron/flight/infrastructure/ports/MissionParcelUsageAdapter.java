package pe.com.agridron.flight.infrastructure.ports;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import pe.com.agridron.field.domain.ports.ParcelUsagePort;
import pe.com.agridron.flight.domain.repositories.MissionRepository;

/**
 * Flight-Operations adapter for the Field bounded context's {@link ParcelUsagePort}.
 *
 * <p>Replaces the placeholder {@code NoActiveMissionsParcelUsageAdapter} once
 * the flight module is active. Marked {@code @Primary} so Spring prefers this bean.</p>
 */
@Primary
@Component
public class MissionParcelUsageAdapter implements ParcelUsagePort {

    private final MissionRepository missionRepository;

    public MissionParcelUsageAdapter(MissionRepository missionRepository) {
        this.missionRepository = missionRepository;
    }

    @Override
    public boolean hasActiveMissions(Long parcelId) {
        return missionRepository.existsActiveMissionForParcel(parcelId);
    }
}
