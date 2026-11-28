package pe.com.agridron.field.domain.model.commands;

/**
 * Command that deletes a fumigation area.
 *
 * @param fumigationAreaId identifier of the fumigation area to delete
 */
public record DeleteFumigationAreaCommand(Long fumigationAreaId) {
}
