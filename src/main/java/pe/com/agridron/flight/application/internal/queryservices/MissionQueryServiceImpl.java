package pe.com.agridron.flight.application.internal.queryservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.agridron.flight.application.queryservices.MissionQueryService;
import pe.com.agridron.flight.domain.model.aggregates.Mission;
import pe.com.agridron.flight.domain.model.queries.GetMissionByIdQuery;
import pe.com.agridron.flight.domain.model.queries.MissionSearchCriteria;
import pe.com.agridron.flight.domain.repositories.MissionRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import java.util.List;

/**
 * Read-only implementation of {@link MissionQueryService}.
 */
@Service
@Transactional(readOnly = true)
public class MissionQueryServiceImpl implements MissionQueryService {

    private final MissionRepository missionRepository;

    public MissionQueryServiceImpl(MissionRepository missionRepository) {
        this.missionRepository = missionRepository;
    }

    @Override
    public Result<Mission, ApplicationError> handle(GetMissionByIdQuery query) {
        return missionRepository.findById(query.missionId())
                .<Result<Mission, ApplicationError>>map(Result::success)
                .orElseGet(() -> Result.failure(
                        ApplicationError.notFound("Mission", String.valueOf(query.missionId()))));
    }

    @Override
    public List<Mission> handle(MissionSearchCriteria criteria) {
        return missionRepository.search(criteria);
    }
}
