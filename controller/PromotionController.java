package com.example.bai4.controller;

import com.example.bai4.dto.request.ApplyPromotionRequest;
import com.example.bai4.dto.request.CreatePromotionRequest;
import com.example.bai4.dto.response.ApiResponse;
import com.example.bai4.entity.Order;
import com.example.bai4.entity.Promotion;
import com.example.bai4.service.PromotionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promo")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    @PostMapping
    public ApiResponse<Promotion> createPromotion(@RequestBody @Valid CreatePromotionRequest request) {
        return ApiResponse.success("Tạo chương trình khuyến mãi thành công", promotionService.createPromotion(request));
    }

    @PostMapping("/apply")
    public ApiResponse<Order> applyPromotion(@RequestBody @Valid ApplyPromotionRequest request) {
        return ApiResponse.success("Áp dụng mã khuyến mãi thành công", promotionService.applyPromotion(request));
    }
}
