package esy.backend.sale;

import esy.dto.retail.QuerySaleByPointOfSaleInput;
import esy.dto.retail.QuerySaleByPointOfSalePayload;
import esy.rest.JsonJpaQueryControllerBase;
import lombok.RequiredArgsConstructor;
import org.springframework.data.rest.webmvc.BasePathAwareController;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

@BasePathAwareController
@RequiredArgsConstructor
public class SaleQueryController extends JsonJpaQueryControllerBase {

    private final SaleService saleService;

    @PostMapping(
            path = "/sale/by-point-of-sale",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseBody
    @Transactional(readOnly = true)
    public QuerySaleByPointOfSalePayload queryAllSaleByPointOfSale(
            @RequestBody final QuerySaleByPointOfSaleInput input) {
        return saleService.queryAllSaleByPointOfSale(input);
    }
}
