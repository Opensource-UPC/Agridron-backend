package pe.com.agridron.field.domain.model.commands;

/**
 * Command that deletes a parcel and its delimited fumigation areas.
 *
 * @param parcelId identifier of the parcel to delete
 */
public record DeleteParcelCommand(Long parcelId) {
}
