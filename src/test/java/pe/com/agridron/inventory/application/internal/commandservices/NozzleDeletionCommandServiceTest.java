package pe.com.agridron.inventory.application.internal.commandservices;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.agridron.inventory.domain.model.commands.DeleteNozzleCommand;
import pe.com.agridron.inventory.domain.repositories.DroneRepository;
import pe.com.agridron.inventory.domain.repositories.NozzleRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests of the deletion of nozzles.
 */
@ExtendWith(MockitoExtension.class)
class NozzleDeletionCommandServiceTest {

    @Mock
    private NozzleRepository nozzleRepository;

    @Mock
    private DroneRepository droneRepository;

    @InjectMocks
    private NozzleCommandServiceImpl service;

    @Test
    void deletesANozzleThatNoDroneUses() {
        when(nozzleRepository.existsById(3L)).thenReturn(true);
        when(droneRepository.existsByNozzleId(3L)).thenReturn(false);

        var result = service.handle(new DeleteNozzleCommand(3L));

        assertThat(result.isSuccess()).isTrue();
        verify(nozzleRepository).deleteById(3L);
    }

    @Test
    void rejectsDeletingANozzleInstalledInADrone() {
        when(nozzleRepository.existsById(3L)).thenReturn(true);
        when(droneRepository.existsByNozzleId(3L)).thenReturn(true);

        var result = service.handle(new DeleteNozzleCommand(3L));

        assertThat(errorCodeOf(result)).isEqualTo("NOZZLE_CONFLICT");
        verify(nozzleRepository, never()).deleteById(any());
    }

    private static String errorCodeOf(Result<?, ApplicationError> result) {
        if (result instanceof Result.Failure<?, ApplicationError> failure) {
            return failure.error().code();
        }
        return null;
    }
}
