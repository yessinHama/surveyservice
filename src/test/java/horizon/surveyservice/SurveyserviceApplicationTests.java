package horizon.surveyservice;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.Mockito.mockStatic;

class SurveyserviceApplicationTest {

	@Test
	void contextLoads() {
		// Vérifie que la classe se charge sans problème
		assertDoesNotThrow(() -> SurveyserviceApplication.main(new String[]{}));
	}

	@Test
	void testMainMethodCallsSpringApplicationRun() {
		try (MockedStatic<SpringApplication> mockedSpring = mockStatic(SpringApplication.class)) {
			String[] args = {"--test"};
			SurveyserviceApplication.main(args);

			// Vérifie que SpringApplication.run a bien été appelé avec notre classe
			mockedSpring.verify(() -> SpringApplication.run(SurveyserviceApplication.class, args));
		}
	}
}
