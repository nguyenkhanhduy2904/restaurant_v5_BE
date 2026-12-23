package com.nkduy.restaurant_application.product.dto.response;

import com.nkduy.restaurant_application.branch.dto.response.BranchInfoResponse;
import com.nkduy.restaurant_application.ingredient.dto.model.IngredientDto;

import java.math.BigDecimal;
import java.util.List;

public record StatisticResponse(
        BigDecimal totalRevenue,
        Long totalProductSold,
        List<ProductSummaryResponse> topProducts,
        Long cancelledOrder,
        Long completedOrder,
        BranchInfoResponse bestBranch

) {
}
