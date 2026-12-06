package edu.green.mall;

import edu.green.common.ApiResponse;
import edu.green.identity.DomainPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
public class SettlementController {
    private final SettlementService service;
    public SettlementController(SettlementService service){this.service=service;}
    @GetMapping("/api/admin/settlement-merchants") public ApiResponse<?> merchants(){return ApiResponse.ok(service.merchants());}
    @GetMapping("/api/admin/settlements") public ApiResponse<?> adminList(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="10")int size){return ApiResponse.ok(service.list(null,page,size));}
    @GetMapping("/api/admin/settlements/{id}") public ApiResponse<?> adminDetail(@PathVariable long id){return ApiResponse.ok(service.detail(id,null));}
    @PostMapping("/api/admin/settlements") public ResponseEntity<?> create(@AuthenticationPrincipal DomainPrincipal actor,@Valid @RequestBody SettlementService.Input input){var result=service.create(actor.id(),input);return ResponseEntity.status(result.duplicate()?200:201).body(ApiResponse.ok(result));}
    @PostMapping("/api/admin/settlements/{id}/confirm") public ApiResponse<?> confirm(@AuthenticationPrincipal DomainPrincipal actor,@PathVariable long id){return ApiResponse.ok(service.confirm(actor.id(),id));}
    @GetMapping("/api/merchant/settlements") public ApiResponse<?> merchantList(@AuthenticationPrincipal DomainPrincipal actor,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="10")int size){return ApiResponse.ok(service.list(actor.merchantId(),page,size));}
    @GetMapping("/api/merchant/settlements/{id}") public ApiResponse<?> merchantDetail(@AuthenticationPrincipal DomainPrincipal actor,@PathVariable long id){return ApiResponse.ok(service.detail(id,actor.merchantId()));}
}
