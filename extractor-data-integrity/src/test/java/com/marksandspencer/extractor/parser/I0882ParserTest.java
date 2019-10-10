package com.marksandspencer.extractor.parser;

import com.marksandspencer.extractor.constants.DataIntegrityConstants;
import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.persistence.DataIntegrityResult;
import com.marksandspencer.extractor.factory.DataIntegrityResultFactory;
import com.marksandspencer.extractor.processor.DataIntegrityProcessor;
import com.marksandspencer.extractor.processor.PurchaseOrderDataIntegrityProcessor;
import com.marksandspencer.extractor.util.I0882MessageCreator;
import com.marksandspencer.utils.xstream.CommonUtils;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;


import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Matchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class I0882ParserTest {

	private final DataIntegrityProcessor purchaseOrderDataIntegrityProcessor = mock(PurchaseOrderDataIntegrityProcessor.class);

	private final CommonUtils commonUtils = mock(CommonUtils.class);

	private final I0882Parser i0882Parser = new I0882Parser(commonUtils, purchaseOrderDataIntegrityProcessor);

	final List<DataIntegrityResult> defaultDataIntegrityResultsList = DataIntegrityResultFactory.createDataIntegrityResultsListForI0180();

	public static I0882Message message;

	public static I0882Message messageWithoutMdInterface;

	public static I0882Message messageWithoutMdHeader;

	public static I0882Message messageWithInvalidDateRange;

	public static I0882Message messageWithDateRangeExceedsMaximum;

	public static I0882Message messageWithoutFranchise;


	@BeforeAll
	public static void getMessage() {
		message = I0882MessageCreator.createBareMinimumI0882MessageForI0180();
		messageWithoutMdInterface = I0882MessageCreator.createI0882MessageWithoutMdInterface();
		messageWithoutMdHeader = I0882MessageCreator.createI0882MessageWithoutMdHeader();
		messageWithInvalidDateRange = I0882MessageCreator.createI0882MessageWithInvalidDateRange();
		messageWithDateRangeExceedsMaximum = I0882MessageCreator.createI0882MessageWithDateRangeExceedsMaximum();
		messageWithoutFranchise = I0882MessageCreator.createI0882MessageWithoutFranchise();

	}

	@Test
	public void testParseMessageToDataIntegrityResult() throws Exception {
		when(purchaseOrderDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		final List<DataIntegrityResult> actualResults = i0882Parser.parseMessageToDataIntegrityResult(message);
		assertEquals(1, actualResults.size());
		assertEquals("ORDERS05_0000001972123330", actualResults.get(0).getSourceTransactionId());
	}

	@Test
	public void testParseMessageToDataIntegrityResultWithoutMdHeader()  {
		when(purchaseOrderDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		Exception exception = Assertions.assertThrows(Exception.class,
				() -> i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdHeader));
		assertEquals(DataIntegrityConstants.MSG_MD_HEADER_IS_NULL_OR_EMPTY, exception.getMessage());
	}

	@Test
	public void testParseMessageToDataIntegrityResultWithoutMdInterface() {
		when(purchaseOrderDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		Exception exception = Assertions.assertThrows(Exception.class,
				() -> i0882Parser.parseMessageToDataIntegrityResult(messageWithoutMdInterface));
		assertEquals(DataIntegrityConstants.MSG_MD_INTERFACE_IS_NULL_OR_EMPTY, exception.getMessage());
	}


	@Test
	public void testParseMessageToDataIntegrityResultWithInvalidDateRange() {
		when(purchaseOrderDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		Exception exception = Assertions.assertThrows(Exception.class,
				() -> i0882Parser.parseMessageToDataIntegrityResult(messageWithInvalidDateRange));
		assertEquals(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID, exception.getMessage());
	}

	@Test
	public void testParseMessageToDataIntResultWithDateRangeExceedsMax() {
		when(purchaseOrderDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		Exception exception = Assertions.assertThrows(Exception.class,
				() -> i0882Parser.parseMessageToDataIntegrityResult(messageWithDateRangeExceedsMaximum));
		assertEquals(DataIntegrityConstants.MSG_AS_DATE_RANGE_EXCEEDS_MAXIMUM_DAYS_OR_IS_INVALID, exception.getMessage());
	}

	@Test
	public void testParseMessageToDataIntegrityResultWithInvalidFranchiseName() throws Exception {
		when(purchaseOrderDataIntegrityProcessor.getDataIntegrityResult(
				any(I0882Message.MdInterface.class), any(Instant.class), any(Instant.class)
		)).thenReturn(defaultDataIntegrityResultsList.get(0));
		Exception exception = Assertions.assertThrows(Exception.class,
				() -> i0882Parser.parseMessageToDataIntegrityResult(messageWithoutFranchise));
		assertEquals(DataIntegrityConstants.MSG_AS_FRANCHISE_NAME_INVALID, exception.getMessage());
	}
}