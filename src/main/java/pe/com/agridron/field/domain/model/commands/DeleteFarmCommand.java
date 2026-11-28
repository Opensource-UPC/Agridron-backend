package pe.com.agridron.field.domain.model.commands;

/**
 * Command that deletes a farm and every parcel it contains.
 *
 * @param farmId identifier of the farm to delete
 */
public record DeleteFarmCommand(Long farmId) {
}
