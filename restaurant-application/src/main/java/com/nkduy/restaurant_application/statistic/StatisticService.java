package com.nkduy.restaurant_application.statistic;

import com.nkduy.restaurant_application.exception.ApiException;
import com.nkduy.restaurant_application.exception.ErrorCode;
import java.util.Map;
import com.nkduy.restaurant_application.branch.dto.response.BranchInfoResponse;
import com.nkduy.restaurant_application.branch.entity.Branch;
import com.nkduy.restaurant_application.branch.repository.BranchRepository;
import com.nkduy.restaurant_application.image.service.StorageUrlService;
import com.nkduy.restaurant_application.ingredient.dto.model.IngredientDto;
import com.nkduy.restaurant_application.ingredient.repository.IngredientRepository;
import com.nkduy.restaurant_application.mapper.BranchMapper;
import com.nkduy.restaurant_application.mapper.IngredientMapper;
import com.nkduy.restaurant_application.mapper.ProductMapper;
import com.nkduy.restaurant_application.order2.entity.OrderStatus;
import com.nkduy.restaurant_application.order2.repository.Order2Repository;
import com.nkduy.restaurant_application.product.dto.response.ProductSummaryResponse;
import com.nkduy.restaurant_application.product.dto.response.StatisticResponse;
import com.nkduy.restaurant_application.product.entity.Product;
import com.nkduy.restaurant_application.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticService {
    private final Order2Repository order2Repository;
    private final BranchRepository branchRepository;
    private final ProductRepository productRepository;
    private final IngredientRepository ingredientRepository;
    private final ProductMapper productMapper;
    private final StorageUrlService storageUrlService;
    private final BranchMapper branchMapper;
    private final IngredientMapper ingredientMapper;


    @Transactional(readOnly = true)
    public StatisticResponse getStatisticInfo(Instant from, Instant to) {
        validateDateRange(from, to);
        BigDecimal totalRevenue = order2Repository.calculateTotalRevenue(
                OrderStatus.COMPLETED,
                from,
                to);

        Long totalItemSold = order2Repository.calculateTotalProductsSold(
                OrderStatus.COMPLETED,
                from,
                to
        );
        Page<Product> productPage =
                productRepository.findBestSellingProducts(
                        from,
                        to,
                        OrderStatus.COMPLETED,
                        PageRequest.of(0, 5)
                );

        List<ProductSummaryResponse> topProducts =
                productPage.getContent()
                        .stream()
                        .map(product -> productMapper.toProductSummaryResponse(product, storageUrlService.getPublicUrl(product.getImages().getFirst().getObjectKey())))
                        .toList();


        Long cancelledOrder = order2Repository.countOrdersByStatusAndDateRange(OrderStatus.CANCELLED, from,to);
        Long completedOrder = order2Repository.countOrdersByStatusAndDateRange(OrderStatus.COMPLETED, from,to);


        BranchInfoResponse bestBranch = branchRepository
                .findBestPerformingBranch(
                        from,
                        to,
                        OrderStatus.COMPLETED,
                        PageRequest.of(0, 1)
                )
                .stream()
                .findFirst()
                .map(branchMapper::toBranchInfoResponse)
                .orElse(null);

//        IngredientDto mostConsumed = ingredientRepository
//                .findMostConsumedIngredient(
//                        from,
//                        to,
//                        OrderStatus.COMPLETED,
//                        PageRequest.of(0, 1)
//                )
//                .stream()
//                .findFirst()
//                .map(ingredientMapper::toIngredientDto)
//                .orElse(null);

        return new StatisticResponse(
                totalRevenue,
                totalItemSold,
                topProducts,
                cancelledOrder,
                completedOrder,
                bestBranch
        );





    }

    private void validateDateRange(Instant from, Instant to) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new ApiException(ErrorCode.INVALID_DATE_RANGE, Map.of(), "'from' must be before or equal to 'to'");
        }
    }
}
