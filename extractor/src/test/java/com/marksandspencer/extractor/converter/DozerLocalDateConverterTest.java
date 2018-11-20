package com.marksandspencer.extractor.converter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
@DisplayName("Test class for DozerLocalDateConverter")
public class DozerLocalDateConverterTest {

	DozerLocalDateConverter dozerLocalDateConverter = new DozerLocalDateConverter();

	@Test
	@DisplayName("Test case to verify dozerTimestampConverter convert is correct and returns timestamp instance")
	public void testDozerConfigWithValidFields() throws Exception {

		final LocalDate result = (LocalDate) dozerLocalDateConverter.convert(null, "2018-10-31", LocalDate.class, String.class);
		assertAll("Testing String to be converted to localDate",
				() -> assertEquals(result.toString(), "2018-10-31"));
	}
}