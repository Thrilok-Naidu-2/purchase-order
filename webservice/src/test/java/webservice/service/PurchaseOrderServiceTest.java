package webservice.service;


import com.marksandspencer.webservice.controller.RestResponseEntityExceptionHandler;
import com.marksandspencer.webservice.domain.PurchaseOrder;
import com.marksandspencer.webservice.exception.NoPurchaseOrderFoundException;
import com.marksandspencer.webservice.factory.PurchaseOrderFactory;
import com.marksandspencer.webservice.repository.PurchaseOrderRepository;
import com.marksandspencer.webservice.service.impl.PurchaseOrderServiceImpl;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.test.web.servlet.MockMvcBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;


import java.util.ArrayList;
import java.util.List;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;


import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
public class PurchaseOrderServiceTest {



    private static final String INITIAL_ORDER_REF = "030";

    private static final String INVALID_INITIAL_ORDER_REF = "000";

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

        when(purchaseOrderRepository.findByInitialOrderRef(INVALID_INITIAL_ORDER_REF)).thenThrow(new NoPurchaseOrderFoundException("No PO found for the given InitialOrderRef"));

        assertThrows(NoPurchaseOrderFoundException.class,
                () -> purchaseOrderService.getPurchaseOrderByInitialOrderRef(INVALID_INITIAL_ORDER_REF));


    }




    @Test
    public void shouldThrowExceptionForGetPurchaseOrderListByInitialOrderRef() {

        final List<PurchaseOrder> polist = new ArrayList<PurchaseOrder>();
        when(purchaseOrderRepository.findByInitialOrderRef(INITIAL_ORDER_REF)).thenReturn(polist);
        assertThrows(NoPurchaseOrderFoundException.class,
                () -> purchaseOrderService.getPurchaseOrderByInitialOrderRef(INITIAL_ORDER_REF));

    }

}
