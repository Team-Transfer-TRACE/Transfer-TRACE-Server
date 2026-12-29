package org.sopt.trace.domain.health.controller;

import lombok.RequiredArgsConstructor;
import org.sopt.trace.domain.health.service.HealthService;
import io.swagger.v3.oas.annotations.Operation;
import org.sopt.trace.global.code.CommonSuccessCode;
import org.sopt.trace.global.response.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class HealthController {
    private final HealthService healthService;

    public record HealthResponse(String status) {}

    @Operation(summary = "서버 상태 확인", description = "데이터베이스 연결이 정상이면 UP을 반환합니다.")
    @GetMapping("/api/health")
    public ApiResponse<HealthResponse> health() {
        healthService.checkDatabase();
        return ApiResponse.success(CommonSuccessCode.SUCCESS, new HealthResponse("UP"));
    }
}
