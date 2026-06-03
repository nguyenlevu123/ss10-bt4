package com.example.bai4.service;

import com.example.bai4.dto.request.ApplyPromotionRequest;
import com.example.bai4.dto.request.CreatePromotionRequest;
import com.example.bai4.entity.Order;
import com.example.bai4.entity.Promotion;
import com.example.bai4.exception.BusinessException;
import com.example.bai4.repository.OrderRepository;
import com.example.bai4.repository.PromotionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class PromotionService {

    private final PromotionRepository promotionRepository;
    private final OrderRepository orderRepository;

    public Promotion createPromotion(CreatePromotionRequest request) {
        try {
            Promotion promotion = Promotion.builder()
                    .code(request.getCode())
                    .discountPercent(request.getDiscountPercent())
                    .isActive(request.getIsActive())
                    .build();

            Promotion savedPromotion = promotionRepository.save(promotion);

            log.info("Created promotion successfully. promoId={}, code={}, discountPercent={}, isActive={}",
                    savedPromotion.getId(),
                    savedPromotion.getCode(),
                    savedPromotion.getDiscountPercent(),
                    savedPromotion.getIsActive());

            return savedPromotion;
        } catch (DataAccessException e) {
            log.error("Database error while creating promotion. code={}", request.getCode(), e);
            throw e;
        }
    }

    @Transactional
    public Order applyPromotion(ApplyPromotionRequest request) {
        try {
            if ("EXPIRED".equalsIgnoreCase(request.getPromoCode())) {
                throw new BusinessException("PROMO_INVALID", "Mã khuyến mãi đã hết hạn hoặc đã bị vô hiệu hóa");
            }

            if ("CRASH".equalsIgnoreCase(request.getPromoCode())) {
                throw new NullPointerException("Giả lập lỗi hệ thống khi áp dụng mã khuyến mãi");
            }

            Order order = orderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> new BusinessException("ORDER_NOT_FOUND", "Không tìm thấy đơn hàng"));

            Promotion promotion = promotionRepository.findByCode(request.getPromoCode())
                    .orElseThrow(() -> new BusinessException("PROMO_INVALID", "Mã khuyến mãi không tồn tại"));

            if (!Boolean.TRUE.equals(promotion.getIsActive())) {
                throw new BusinessException("PROMO_INVALID", "Mã khuyến mãi đã bị vô hiệu hóa");
            }

            Double totalAmount = order.getTotalAmount();
            Double discountAmount = totalAmount * promotion.getDiscountPercent() / 100;
            Double finalAmount = totalAmount - discountAmount;

            order.setDiscountAmount(discountAmount);
            order.setFinalAmount(finalAmount);

            Order savedOrder = orderRepository.save(order);

            log.info("Applied promotion successfully. orderId={}, promoCode={}, discountPercent={}, discountAmount={}, finalAmount={}",
                    order.getId(),
                    promotion.getCode(),
                    promotion.getDiscountPercent(),
                    discountAmount,
                    finalAmount);

            return savedOrder;
        } catch (BusinessException e) {
            throw e;
        } catch (DataAccessException e) {
            log.error("Database error while applying promotion. orderId={}, promoCode={}",
                    request.getOrderId(), request.getPromoCode(), e);
            throw e;
        }
    }
}
