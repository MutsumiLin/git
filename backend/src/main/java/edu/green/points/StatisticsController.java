package edu.green.points;

import edu.green.common.ApiResponse;
import edu.green.identity.DomainPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class StatisticsController {
    private final StatisticsService stats;private final MerchantPointService points;
    public StatisticsController(StatisticsService stats,MerchantPointService points){this.stats=stats;this.points=points;}
    @GetMapping("/api/me/statistics") public ApiResponse<?> personal(@AuthenticationPrincipal DomainPrincipal user){return ApiResponse.ok(stats.personal(user.id()));}
    @GetMapping("/api/admin/statistics") public ApiResponse<?> platform(){return ApiResponse.ok(stats.platform());}
    @GetMapping("/api/merchant/statistics") public ApiResponse<?> merchant(@AuthenticationPrincipal DomainPrincipal user){return ApiResponse.ok(stats.merchant(user.merchantId()));}
    @GetMapping("/api/merchant/point-ledger") public ApiResponse<?> ledger(@AuthenticationPrincipal DomainPrincipal user,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="10")int size){return ApiResponse.ok(points.ledger(user.merchantId(),page,size));}
}
