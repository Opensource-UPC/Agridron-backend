package pe.com.agridron.inventory.application.internal.commandservices;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pe.com.agridron.inventory.application.internal.time.BusinessDate;
import pe.com.agridron.inventory.domain.model.aggregates.Agrochemical;
import pe.com.agridron.inventory.domain.model.commands.CreateAgrochemicalCommand;
import pe.com.agridron.inventory.domain.model.commands.DeleteAgrochemicalCommand;
import pe.com.agridron.inventory.domain.repositories.AgrochemicalRepository;
import pe.com.agridron.shared.application.result.ApplicationError;
import pe.com.agridron.shared.application.result.Result;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgrochemicalCommandServiceImplTest {

    @Mock
    private AgrochemicalRepository agrochemicalRepository;

    @InjectMocks
    private AgrochemicalCommandServiceImpl service;

    @Test
    void registersAnAgrochemical() {
        when(agrochemicalRepository.save(any(Agrochemical.class))).thenAnswer(returnsFirstArg());

        var command = new CreateAgrochemicalCommand(
                "Glifosato 480",
                "Herbicida",
                "Glifosato",
                2.5,
                120.0,
                20.0,
                BusinessDate.today().plusMonths(6));
        var result = service.handle(command);

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.toOptional().orElseThrow().getName()).isEqualTo("Glifosato 480");
    }

    @Test
    void rejectsAnExpiredProduct() {
        var command = new CreateAgrochemicalCommand(
                "Glifosato 480",
                "Herbicida",
                "Glifosato",
                2.5,
                120.0,
                20.0,
                BusinessDate.today().minusDays(1));
        var result = service.handle(command);

        assertThat(errorCodeOf(result)).isEqualTo("VALIDATION_ERROR");
        verify(agrochemicalRepository, never()).save(any(Agrochemical.class));
    }

    @Test
    void returnsSupplyNotFoundWhenDeletingAMissingProduct() {
        when(agrochemicalRepository.existsById(99L)).thenReturn(false);

        var result = service.handle(new DeleteAgrochemicalCommand(99L));

        assertThat(errorCodeOf(result)).isEqualTo("SUPPLY_NOT_FOUND");
        verify(agrochemicalRepository, never()).deleteById(any());
    }

    private static String errorCodeOf(Result<?, ApplicationError> result) {
        if (result instanceof Result.Failure<?, ApplicationError> failure) {
            return failure.error().code();
        }
        return null;
    }
}
