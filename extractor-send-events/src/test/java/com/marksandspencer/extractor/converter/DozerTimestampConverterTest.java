package com.marksandspencer.extractor.converter;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
@DisplayName("Test class for DozerTimestampConverter")
public class DozerTimestampConverterTest {

    DozerTimestampConverter dozerTimestampConverter = new DozerTimestampConverter();

    @Test
    @DisplayName("Test case to verify dozerTimestampConverter convert is correct and returns timestamp instance")
    public void testDozerConfigWithValidFields() throws Exception {

        final Instant result = (Instant) dozerTimestampConverter.convert(null, "2018-10-31T08:50:38", Instant.class, String.class);
        assertAll("Testing String to be converted to Timestamp",
                () -> assertEquals("2018-10-31T08:50:38Z", result.toString()));
    }
}