package com.example.bai4.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ApplyPromotionRequest {

    @NotNull(message = "Order id không được để trống")
    Long orderId;

    @NotBlank(message = "Mã khuyến mãi không được để trống")
    String promoCode;
}
