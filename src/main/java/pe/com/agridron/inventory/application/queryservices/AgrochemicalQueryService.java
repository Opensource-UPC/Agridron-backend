package pe.com.agridron.inventory.application.queryservices;

import pe.com.agridron.inventory.domain.model.aggregates.Agrochemical;
import pe.com.agridron.inventory.domain.model.queries.GetAgrochemicalByIdQuery;
import pe.com.agridron.inventory.domain.model.queries.GetAllAgrochemicalsQuery;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import java.util.List;

/**
 * Queries for agrochemical products.
 */
public interface AgrochemicalQueryService {

    /** Returns the product, or {@code SUPPLY_NOT_FOUND} if it does not exist. */
    Result<Agrochemical, ApplicationError> handle(GetAgrochemicalByIdQuery query);

    List<Agrochemical> handle(GetAllAgrochemicalsQuery query);
}
