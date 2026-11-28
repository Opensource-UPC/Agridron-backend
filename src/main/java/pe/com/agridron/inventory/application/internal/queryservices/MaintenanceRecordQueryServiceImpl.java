package pe.com.agridron.inventory.application.internal.queryservices;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.com.agridron.inventory.application.queryservices.MaintenanceRecordQueryService;
import pe.com.agridron.inventory.domain.model.aggregates.MaintenanceRecord;
import pe.com.agridron.inventory.domain.model.queries.GetAllMaintenanceRecordsQuery;
import pe.com.agridron.inventory.domain.model.queries.GetMaintenanceRecordByIdQuery;
import pe.com.agridron.inventory.domain.repositories.MaintenanceRecordRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import java.util.List;

/**
 * Implementation of the queries for the technical history of the drones.
 */
@Service
@Transactional(readOnly = true)
public class MaintenanceRecordQueryServiceImpl implements MaintenanceRecordQueryService {

    private final MaintenanceRecordRepository maintenanceRecordRepository;

    public MaintenanceRecordQueryServiceImpl(MaintenanceRecordRepository maintenanceRecordRepository) {
        this.maintenanceRecordRepository = maintenanceRecordRepository;
    }

    @Override
    public Result<MaintenanceRecord, ApplicationError> handle(GetMaintenanceRecordByIdQuery query) {
        var maintenanceRecord = maintenanceRecordRepository.findById(query.maintenanceRecordId());
        if (maintenanceRecord.isEmpty()) {
            return Result.failure(ApplicationError.notFound(
                    "Maintenance",
                    String.valueOf(query.maintenanceRecordId())));
        }
        return Result.success(maintenanceRecord.get());
    }

    @Override
    public List<MaintenanceRecord> handle(GetAllMaintenanceRecordsQuery query) {
        return maintenanceRecordRepository.findAll();
    }
}
