package horizon.surveyservice.exeptions;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BadRequestExceptionTest {

    @Test
    void shouldCreateBadRequestExceptionWithMessage() {
        // Arrange
        String message = "Invalid request data";

        // Act
        BadRequestException exception = new BadRequestException(message);

        // Assert
        assertThat(exception).isInstanceOf(BadRequestException.class);
        assertThat(exception.getMessage()).isEqualTo(message);
    }

    @Test
    void shouldThrowBadRequestException() {
        // Act & Assert
        BadRequestException thrown = assertThrows(
                BadRequestException.class,
                () -> { throw new BadRequestException("Something went wrong"); }
        );

        assertThat(thrown.getMessage()).isEqualTo("Something went wrong");
    }
}
