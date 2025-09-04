package horizon.surveyservice.exeptions;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class LockedExceptionTest {

    @Test
    void shouldCreateLockedExceptionWithMessage() {
        // Arrange
        String message = "Resource is locked";

        // Act
        LockedException exception = new LockedException(message);

        // Assert
        assertThat(exception).isInstanceOf(LockedException.class);
        assertThat(exception.getMessage()).isEqualTo(message);
    }

    @Test
    void shouldThrowLockedException() {
        // Act & Assert
        LockedException thrown = assertThrows(
                LockedException.class,
                () -> { throw new LockedException("Access forbidden: resource locked"); }
        );

        assertThat(thrown.getMessage()).isEqualTo("Access forbidden: resource locked");
    }
}
