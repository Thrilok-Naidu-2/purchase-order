package webservice.service;


import com.marksandspencer.webservice.controller.RestResponseEntityExceptionHandler;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.enums.PurchaseOrderType;
import com.marksandspencer.webservice.domain.enums.Season;
import com.marksandspencer.webservice.domain.request.enums.OrderType;
import com.marksandspencer.webservice.domain.wrappers.request.InitialOrderRefs;
import com.marksandspencer.webservice.domain.wrappers.response.PurchaseOrderWrapper;
import com.marksandspencer.webservice.exception.NoPurchaseOrderFoundException;
import com.marksandspencer.webservice.exception.ValidationException;
import com.marksandspencer.webservice.factory.PurchaseOrderFactory;
import com.marksandspencer.webservice.repository.PurchaseOrderRepository;
import com.marksandspencer.webservice.service.impl.PurchaseOrderServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Rule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.rules.ExpectedException;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.hamcrest.number.OrderingComparison.greaterThanOrEqualTo;
import static org.hamcrest.number.OrderingComparison.lessThanOrEqualTo;
import static org.junit.Assert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class PurchaseOrderServiceTest {


	private static final String INITIAL_ORDER_REF = "030";

	private static final String INITIAL_ORDER_REF_2 = "031";

	private static final String ORDER_NO = "0000000011600593";

    private static final String PRODUCT_ID = "000000021200085001";

	private static final Season SEASON = Season.AUTUMN_WINTER;

	private static final String INVALID_ID = "000";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;


    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final LocalDate ISO_DATE = LocalDate.parse("2018-01-02", formatter);

    private static final String DELIVERY_FROM_ISO_DATE_STRING = "2018-01-01";

    private static final String DELIVERY_TO_ISO_DATE_STRING = "2018-01-03";

    private static final LocalDate DELIVERY_FROM_ISO_DATE = LocalDate.parse(DELIVERY_FROM_ISO_DATE_STRING, formatter);

    private static final LocalDate DELIVERY_TO_ISO_DATE = LocalDate.parse(DELIVERY_TO_ISO_DATE_STRING, formatter);

    private static final String DATE_INVALID_STRING = "invalid";

    private final PurchaseOrderWrapper defaultPurchaseOrder = PurchaseOrderFactory.createPurchaseOrderForId(ORDER_NO);

	private final PageRequest defaultPageRequest = PageRequest.of(PAGE_NO, PAGE_SIZE);

	private final Optional<PurchaseOrderType>  purchaseOrderType = Optional.of(PurchaseOrderType.ZP1);

	private final Optional<PurchaseOrderType> nullPurchaseOrderType = Optional.empty();

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    @Mock
    private PurchaseOrderRepository purchaseOrderRepository;


    @InjectMocks
    private PurchaseOrderServiceImpl purchaseOrderService;


    @BeforeEach
    public void setup() {

        final MockMvcBuilder mockMvcBuilder = MockMvcBuilders.standaloneSetup(purchaseOrderService)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver()).setControllerAdvice(new RestResponseEntityExceptionHandler());
        RestAssuredMockMvc.standaloneSetup(mockMvcBuilder);

    }


    @Test
    public void shouldGetPurchaseOrderListByInitialOrderRef() {

        when(purchaseOrderRepository.findByInitialOrderRef(INITIAL_ORDER_REF)).thenReturn(PurchaseOrderFactory.createPurchaseOrderListForInitialOrderRef(INITIAL_ORDER_REF));

        final List<PurchaseOrder> polist = purchaseOrderService.getPurchaseOrderByInitialOrderRef(INITIAL_ORDER_REF);

        assertNotNull(polist);
        assertEquals(INITIAL_ORDER_REF, polist.get(0).getInitialOrderRef());
        assertEquals("0000000011600593", polist.get(0).getOrderNumber());


    }


    @Test
    public void shouldThrowNoPurchaseOrderFoundExceptionForGetPurchaseOrderListByInitialOrderRef() {

        when(purchaseOrderRepository.findByInitialOrderRef(INVALID_ID)).thenThrow(new NoPurchaseOrderFoundException("No PO found for the given InitialOrderRef"));

        assertThrows(NoPurchaseOrderFoundException.class,
                () -> purchaseOrderService.getPurchaseOrderByInitialOrderRef(INVALID_ID));


    }


    @Test
    public void shouldThrowExceptionForGetPurchaseOrderListByInitialOrderRef() {

        final List<PurchaseOrder> polist = new ArrayList<PurchaseOrder>();
        when(purchaseOrderRepository.findByInitialOrderRef(INITIAL_ORDER_REF)).thenReturn(polist);
        assertThrows(NoPurchaseOrderFoundException.class,
                () -> purchaseOrderService.getPurchaseOrderByInitialOrderRef(INITIAL_ORDER_REF));

    }

	@Test
	public void shouldGetPurchaseOrderListByMultipleInitialOrderRef() {

		InitialOrderRefs initialOrderRefs = new InitialOrderRefs();
		initialOrderRefs.setInitialOrderRefs(Arrays.asList(INITIAL_ORDER_REF, INITIAL_ORDER_REF_2));
		when(purchaseOrderRepository.findByInitialOrderRefIn(null, initialOrderRefs.getInitialOrderRefs())).thenReturn(PurchaseOrderFactory.createPaginatedPurchaseOrderListForInitialOrderRef(INITIAL_ORDER_REF, INITIAL_ORDER_REF_2));

		final Page<PurchaseOrder> poPaginated = purchaseOrderService.getPurchaseOrderByInitialOrderRefs(null, initialOrderRefs);

		List<PurchaseOrder> poList = poPaginated.getContent();

		assertNotNull(poList);
		assertEquals(INITIAL_ORDER_REF, poList.get(0).getInitialOrderRef());
		assertEquals(INITIAL_ORDER_REF_2, poList.get(1).getInitialOrderRef());
		assertEquals("0000000011600593", poList.get(0).getOrderNumber());

	}

	@Test
	public void shouldThrowNoPurchaseOrderFoundExceptionForInvalidInitialOrderRefs() {
		InitialOrderRefs initialOrderRefs = new InitialOrderRefs();
		initialOrderRefs.setInitialOrderRefs(Collections.singletonList(INVALID_ID));

		when(purchaseOrderRepository.findByInitialOrderRefIn(null, initialOrderRefs.getInitialOrderRefs())).thenReturn(null);

		assertThrows(NoPurchaseOrderFoundException.class,
				() -> purchaseOrderService.getPurchaseOrderByInitialOrderRefs(null, initialOrderRefs));

	}

	@Test
	public void shouldThrowNoPurchaseOrderFoundExceptionForEmptyInitialOrderRefs() {
		InitialOrderRefs initialOrderRefs = new InitialOrderRefs();
		initialOrderRefs.setInitialOrderRefs(Collections.emptyList());

		when(purchaseOrderRepository.findByInitialOrderRefIn(null, initialOrderRefs.getInitialOrderRefs())).thenReturn(new PageImpl(Collections.emptyList()));

		assertThrows(NoPurchaseOrderFoundException.class,
				() -> purchaseOrderService.getPurchaseOrderByInitialOrderRefs(null, initialOrderRefs));

	}

    @Test
    public void shouldGetPurchaseOrderListingWhenDeliveryFromDateIsNull() {

        defaultPurchaseOrder.setRequestedDeliveryDate(ISO_DATE);
        defaultPurchaseOrder.getLineItems().get(0).setProductId(PRODUCT_ID);

        final Page<PurchaseOrderWrapper> pagepurchaseOrder = new PageImpl<>(Collections.singletonList(defaultPurchaseOrder));
        when(purchaseOrderRepository.listPurchaseOrdersByProductIdOrderTypeAndDates(
                PRODUCT_ID,
                null,
                DELIVERY_TO_ISO_DATE,
                OrderType.PURCHASE_ORDER,
                purchaseOrderType, defaultPageRequest)).thenReturn(pagepurchaseOrder);

        final Page<PurchaseOrderWrapper> listing = purchaseOrderService.getPurchaseOrderListingsByDate(PRODUCT_ID, defaultPageRequest, null, DELIVERY_TO_ISO_DATE_STRING, OrderType.PURCHASE_ORDER, purchaseOrderType);

        assertEquals(listing.getContent().size(), 1);
        assertEquals(listing.getContent().get(0).getOrderNumber(), ORDER_NO);
        assertEquals(listing.getContent().get(0).getInitialOrderRef(), INITIAL_ORDER_REF);
        assertThat(listing.getContent().get(0).getRequestedDeliveryDate(), lessThanOrEqualTo(DELIVERY_TO_ISO_DATE));
    }


    @Test
    public void shouldThrowValidationExceptionForGetPurchaseOrderListingInvalidDeliveryFromDate() {
        assertThrows(ValidationException.class,
                () -> purchaseOrderService.getPurchaseOrderListingsByDate(PRODUCT_ID, defaultPageRequest, DATE_INVALID_STRING, DELIVERY_TO_ISO_DATE_STRING, OrderType.PURCHASE_ORDER, purchaseOrderType));
    }


    @Test
    public void shouldGetPurchaseOrderListingWhenDeliveryToDateIsNull() {
        defaultPurchaseOrder.setRequestedDeliveryDate(ISO_DATE);
        defaultPurchaseOrder.getLineItems().get(0).setProductId(PRODUCT_ID);
        final Page<PurchaseOrderWrapper> pagepurchaseOrder = new PageImpl<>(Collections.singletonList(defaultPurchaseOrder));
        when(purchaseOrderRepository.listPurchaseOrdersByProductIdOrderTypeAndDates(
                PRODUCT_ID,
                DELIVERY_FROM_ISO_DATE,
                null,
                OrderType.PURCHASE_ORDER,
                purchaseOrderType, defaultPageRequest)).thenReturn(pagepurchaseOrder);

        final Page<PurchaseOrderWrapper> listing = purchaseOrderService.getPurchaseOrderListingsByDate(PRODUCT_ID, defaultPageRequest, DELIVERY_FROM_ISO_DATE_STRING, null, OrderType.PURCHASE_ORDER, purchaseOrderType);

        assertEquals(listing.getContent().size(), 1);
        assertEquals(listing.getContent().get(0).getOrderNumber(), ORDER_NO);
        assertEquals(listing.getContent().get(0).getInitialOrderRef(), INITIAL_ORDER_REF);
        assertThat(listing.getContent().get(0).getRequestedDeliveryDate(), greaterThanOrEqualTo(DELIVERY_FROM_ISO_DATE));
    }


    @Test
    public void shouldThrowValidationExceptionForGetPurchaseOrderListingInvalidDeliveryToDate() {
        assertThrows(ValidationException.class,
                () -> purchaseOrderService.getPurchaseOrderListingsByDate(PRODUCT_ID, defaultPageRequest, DELIVERY_FROM_ISO_DATE_STRING, DATE_INVALID_STRING, OrderType.PURCHASE_ORDER, purchaseOrderType));
    }


    @Test
    public void shouldGetPurchaseOrderListingWhenAllOptionalParametersAreNull() {

        when(purchaseOrderRepository.listPurchaseOrdersByProductIdOrderTypeAndDates(null, null, null, null, nullPurchaseOrderType, defaultPageRequest)).thenReturn(new PageImpl<>(Collections.singletonList(defaultPurchaseOrder)));

        final Page<PurchaseOrderWrapper> listing = purchaseOrderService.getPurchaseOrderListingsByDate(null, defaultPageRequest, null, null, null, nullPurchaseOrderType);

        assertEquals(listing.getContent().size(), 1);
        assertEquals(listing.getContent().get(0).getOrderNumber(), ORDER_NO);
        assertEquals(listing.getContent().get(0).getInitialOrderRef(), INITIAL_ORDER_REF);

        verify(purchaseOrderRepository, times(1)).listPurchaseOrdersByProductIdOrderTypeAndDates(null, null, null, null, nullPurchaseOrderType, defaultPageRequest);
    }


    @Test
    public void shouldGetPurchaseOrderListingWhenAllOptionalParametersAreProvided() {
        defaultPurchaseOrder.setRequestedDeliveryDate(ISO_DATE);
        final Page<PurchaseOrderWrapper> pagepurchaseOrder = new PageImpl<>(Collections.singletonList(defaultPurchaseOrder));
        when(purchaseOrderRepository.listPurchaseOrdersByProductIdOrderTypeAndDates(
                PRODUCT_ID,
                DELIVERY_FROM_ISO_DATE,
                DELIVERY_TO_ISO_DATE,
                OrderType.PURCHASE_ORDER,
                purchaseOrderType, defaultPageRequest)).thenReturn(pagepurchaseOrder);

        final Page<PurchaseOrderWrapper> listing = purchaseOrderService.getPurchaseOrderListingsByDate(PRODUCT_ID, defaultPageRequest, DELIVERY_FROM_ISO_DATE_STRING, DELIVERY_TO_ISO_DATE_STRING, OrderType.PURCHASE_ORDER, purchaseOrderType);

        assertEquals(listing.getContent().size(), 1);
        assertEquals(listing.getContent().get(0).getOrderNumber(), ORDER_NO);
        assertEquals(listing.getContent().get(0).getInitialOrderRef(), INITIAL_ORDER_REF);
        assertThat(listing.getContent().get(0).getRequestedDeliveryDate(), greaterThanOrEqualTo(DELIVERY_FROM_ISO_DATE));
        assertThat(listing.getContent().get(0).getRequestedDeliveryDate(), lessThanOrEqualTo(DELIVERY_TO_ISO_DATE));

    }

    @Test
    public void shouldGetPurchaseOrderListingForOrderTypeSto() {
        defaultPurchaseOrder.setRequestedDeliveryDate(ISO_DATE);
        defaultPurchaseOrder.setOrderType(com.marksandspencer.webservice.domain.enums.OrderType.STO);
        final Page<PurchaseOrderWrapper> pagepurchaseOrder = new PageImpl<>(Collections.singletonList(defaultPurchaseOrder));
        when(purchaseOrderRepository.listPurchaseOrdersByProductIdOrderTypeAndDates(
                PRODUCT_ID,
                DELIVERY_FROM_ISO_DATE,
                DELIVERY_TO_ISO_DATE,
                OrderType.STO,
                purchaseOrderType, defaultPageRequest)).thenReturn(pagepurchaseOrder);

        final Page<PurchaseOrderWrapper> listing = purchaseOrderService.getPurchaseOrderListingsByDate(PRODUCT_ID, defaultPageRequest, DELIVERY_FROM_ISO_DATE_STRING, DELIVERY_TO_ISO_DATE_STRING, OrderType.STO, purchaseOrderType);

        assertEquals(listing.getContent().size(), 1);
        assertEquals(listing.getContent().get(0).getOrderNumber(), ORDER_NO);
        assertEquals(listing.getContent().get(0).getInitialOrderRef(), INITIAL_ORDER_REF);
        assertThat(listing.getContent().get(0).getRequestedDeliveryDate(), greaterThanOrEqualTo(DELIVERY_FROM_ISO_DATE));
        assertThat(listing.getContent().get(0).getRequestedDeliveryDate(), lessThanOrEqualTo(DELIVERY_TO_ISO_DATE));
    }

}
