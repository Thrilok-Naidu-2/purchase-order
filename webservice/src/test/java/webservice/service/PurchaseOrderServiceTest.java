package webservice.service;


import com.marksandspencer.webservice.controller.RestResponseEntityExceptionHandler;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.domain.response.PurchaseOrderList;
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

import static org.junit.Assert.assertThat;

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

import static org.hamcrest.number.OrderingComparison.greaterThanOrEqualTo;
import static org.hamcrest.number.OrderingComparison.lessThanOrEqualTo;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;



import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class PurchaseOrderServiceTest {


    @Rule
    public ExpectedException thrown = ExpectedException.none();

    private static final String INITIAL_ORDER_REF = "030";

    private static final String ORDER_NO = "0000000011600593";

    private static final String PRODUCT_ID = "000000021200085001";

    private static final String INVALID_ID = "000";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private final PurchaseOrder defaultPurchaseOrder = PurchaseOrderFactory.createPurchaseOrderForId(ORDER_NO);

    private final PageRequest defaultPageRequest = new PageRequest(PAGE_NO, PAGE_SIZE);

    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final LocalDate ISO_DATE = LocalDate.parse("2018-01-02", formatter);

    private static final String UPDATED_FROM_ISO_DATE_STRING = "2018-01-01";

    private static final String UPDATED_TO_ISO_DATE_STRING = "2018-01-03";

    private static final LocalDate UPDATED_FROM_ISO_DATE = LocalDate.parse(UPDATED_FROM_ISO_DATE_STRING, formatter);

    private static final LocalDate UPDATED_TO_ISO_DATE = LocalDate.parse(UPDATED_TO_ISO_DATE_STRING , formatter);

    private static final String DATE_INVALID_STRING = "invalid";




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
        assertEquals(polist.get(0).getInitialOrderRef(), INITIAL_ORDER_REF);
        assertEquals(polist.get(0).getOrderNumber(), "48484848");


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
    public void shouldGetPurchaseOrderListByProductId() {

        when(purchaseOrderRepository.findByProductId(defaultPageRequest, PRODUCT_ID)).thenReturn(new PageImpl<PurchaseOrder>(Collections.singletonList(defaultPurchaseOrder)));

        final Page<PurchaseOrder> polist = purchaseOrderService.getPurchaseOrderByProductId(PRODUCT_ID);

        assertNotNull(polist);
        assertEquals(polist.getContent().get(0).getOrderNumber(), "0000000011600593");


    }


    @Test
    public void shouldThrowNoPurchaseOrderFoundExceptionForGetPurchaseOrderListByProductId() {

        when(purchaseOrderRepository.findByProductId(defaultPageRequest, INVALID_ID)).thenThrow(new NoPurchaseOrderFoundException("No PO found for the given Product ID"));

        assertThrows(NoPurchaseOrderFoundException.class,
                () -> purchaseOrderService.getPurchaseOrderByProductId(INVALID_ID));


    }

    @Test
    public void shouldThrowExceptionForGetPurchaseOrderListByProductId() {

        final List<PurchaseOrder> polist = new ArrayList<PurchaseOrder>();
        when(purchaseOrderRepository.findByProductId(defaultPageRequest, PRODUCT_ID)).thenReturn(new PageImpl<>(polist));
        assertThrows(NoPurchaseOrderFoundException.class,
                () -> purchaseOrderService.getPurchaseOrderByProductId(PRODUCT_ID));

    }


    @Test
    public void shouldGetPurchaseOrderListingWhenUpdatedFromDateIsNull() {

        defaultPurchaseOrder.setRequestedDeliveryDate(ISO_DATE);
        defaultPurchaseOrder.getLineItems().get(0).setProductId(PRODUCT_ID);

        final Page<PurchaseOrder> pagepurchaseOrder = new PageImpl<>(Collections.singletonList(defaultPurchaseOrder));
        when(purchaseOrderRepository.listPurchaseOrdersByDate(
                PRODUCT_ID,
                null,
                UPDATED_TO_ISO_DATE,
                defaultPageRequest)).thenReturn(pagepurchaseOrder);

        final Page<PurchaseOrderList> listing = purchaseOrderService.getPurchaseOrderListingsByDate(PRODUCT_ID, defaultPageRequest, null, UPDATED_TO_ISO_DATE_STRING);

        assertEquals(listing.getContent().size(), 1);
        assertEquals(listing.getContent().get(0).getOrderNumber(), ORDER_NO);
        assertEquals(listing.getContent().get(0).getInitialOrderRef(), INITIAL_ORDER_REF);
        assertThat(listing.getContent().get(0).getRequestedDeliveryDate(), lessThanOrEqualTo(UPDATED_TO_ISO_DATE));
    }


    @Test
    public void shouldThrowValidationExceptionForGetPurchaseOrderListingInvalidUpdatedFromDate() {
        assertThrows(ValidationException.class,
                () -> purchaseOrderService.getPurchaseOrderListingsByDate(PRODUCT_ID, defaultPageRequest, DATE_INVALID_STRING, UPDATED_TO_ISO_DATE_STRING));
    }



    @Test
    public void shouldGetPurchaseOrderListingWhenUpdatedToDateIsNull() {
        defaultPurchaseOrder.setRequestedDeliveryDate(ISO_DATE);
        defaultPurchaseOrder.getLineItems().get(0).setProductId(PRODUCT_ID);
        final Page<PurchaseOrder> pagepurchaseOrder = new PageImpl<>(Collections.singletonList(defaultPurchaseOrder));
        when(purchaseOrderRepository.listPurchaseOrdersByDate(
                PRODUCT_ID,
                UPDATED_FROM_ISO_DATE,
                null,
                defaultPageRequest)).thenReturn(pagepurchaseOrder);

        final Page<PurchaseOrderList> listing = purchaseOrderService.getPurchaseOrderListingsByDate(PRODUCT_ID, defaultPageRequest, UPDATED_FROM_ISO_DATE_STRING, null);

        assertEquals(listing.getContent().size(), 1);
        assertEquals(listing.getContent().get(0).getOrderNumber(), ORDER_NO);
        assertEquals(listing.getContent().get(0).getInitialOrderRef(), INITIAL_ORDER_REF);
        assertThat(listing.getContent().get(0).getRequestedDeliveryDate(), greaterThanOrEqualTo(UPDATED_FROM_ISO_DATE));
    }


    @Test
    public void shouldThrowValidationExceptionForGetPurchaseOrderListingInvalidUpdatedToDate() {
        assertThrows(ValidationException.class,
                () -> purchaseOrderService.getPurchaseOrderListingsByDate(PRODUCT_ID, defaultPageRequest, UPDATED_FROM_ISO_DATE_STRING, DATE_INVALID_STRING));
    }



    @Test
    public void shouldGetPurchaseOrderListingWhenAllOptionalParametersAreNull() {

        when(purchaseOrderRepository.findByProductId(defaultPageRequest, PRODUCT_ID)).thenReturn(new PageImpl<>(Collections.singletonList(defaultPurchaseOrder)));

        final Page<PurchaseOrderList> listing = purchaseOrderService.getPurchaseOrderListingsByDate(PRODUCT_ID, defaultPageRequest, null, null);

        assertEquals(listing.getContent().size(), 1);
        assertEquals(listing.getContent().get(0).getOrderNumber(), ORDER_NO);
        assertEquals(listing.getContent().get(0).getInitialOrderRef(), INITIAL_ORDER_REF);
    }


    @Test
    public void shouldGetPurchaseOrderListingWhenAllOptionalParametersAreProvided() {
        defaultPurchaseOrder.setRequestedDeliveryDate(ISO_DATE);
        final Page<PurchaseOrder> pagepurchaseOrder = new PageImpl<>(Collections.singletonList(defaultPurchaseOrder));
        when(purchaseOrderRepository.listPurchaseOrdersByDate(
                PRODUCT_ID,
                UPDATED_FROM_ISO_DATE,
                UPDATED_TO_ISO_DATE,
                defaultPageRequest)).thenReturn(pagepurchaseOrder);

        final Page<PurchaseOrderList> listing = purchaseOrderService.getPurchaseOrderListingsByDate(PRODUCT_ID, defaultPageRequest, UPDATED_FROM_ISO_DATE_STRING, UPDATED_TO_ISO_DATE_STRING);

        assertEquals(listing.getContent().size(), 1);
        assertEquals(listing.getContent().get(0).getOrderNumber(), ORDER_NO);
        assertEquals(listing.getContent().get(0).getInitialOrderRef(), INITIAL_ORDER_REF);
        assertThat(listing.getContent().get(0).getRequestedDeliveryDate(), greaterThanOrEqualTo(UPDATED_FROM_ISO_DATE));
        assertThat(listing.getContent().get(0).getRequestedDeliveryDate(), lessThanOrEqualTo(UPDATED_TO_ISO_DATE));
    }

}
