package in.getepay.controller;

import in.getepay.dto.RequeryResponse;
import in.getepay.service.RequeryService;
import in.getepay.util.ConfigurationConstant;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for invoking Requery API against pending transactions.
 *
 * Exposes endpoints to trigger requery manually (can be hooked into
 * scheduler/cron later).
 */
@RestController
@RequestMapping(ConfigurationConstant.REQUERY_BASE)
public class RequeryController {

    private final RequeryService requeryService;

    public RequeryController(RequeryService requeryService) {
        this.requeryService = requeryService;
    }

    /**
     * Trigger requery for all PENDING transactions (status=3).
     *
     * @return list of responses for each requery attempt
     */
    @PostMapping(ConfigurationConstant.REQUERY_PENDING)
    public ResponseEntity<List<RequeryResponse>> requeryPending() {
        List<RequeryResponse> responses = requeryService.requeryPendingTransactions();
        return ResponseEntity.ok(responses);
    }
}
