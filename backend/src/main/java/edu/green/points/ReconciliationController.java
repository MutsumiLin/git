package edu.green.points;
import edu.green.common.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
public class ReconciliationController {
    private final ReconciliationService service;
    public ReconciliationController(ReconciliationService service) { this.service=service; }
    @GetMapping("/api/admin/reconciliation")
    public ApiResponse<ReconciliationService.Report> inspect() { return ApiResponse.ok(service.inspect()); }
}
