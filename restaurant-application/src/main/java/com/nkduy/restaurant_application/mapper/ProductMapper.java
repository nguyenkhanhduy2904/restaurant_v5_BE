package com.nkduy.restaurant_application.mapper;

import com.nkduy.restaurant_application.image.service.StorageUrlService;
import com.nkduy.restaurant_application.ingredient.entity.Ingredient;
import com.nkduy.restaurant_application.product.dto.response.*;
import com.nkduy.restaurant_application.product.entity.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ProductMapper {
    private final IngredientMapper ingredientMapper;
    private final StorageUrlService storageUrlService;

    public TagResponse toTagResponse(Tag tag) {
        return new TagResponse(tag.getId(), tag.getName(), tag.getStatus());
    }

    public ProductResponse toProductResponse(Product product, Map<Integer, String> images, Map<String, Double> ingredientsMap) {

        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getUnitPrice(),
                product.getDescription(),
                product.getStatus(),
                product.getTags().stream()
                        .map(Tag::getId)
                        .collect(Collectors.toSet()),
                images,
                ingredientsMap
        );
    }

    public ProductSummaryResponse toProductSummaryResponse(Product product, String thumbnailImg){
        return new ProductSummaryResponse(
                product.getId(),
                product.getName(),
                product.getUnitPrice(),
                product.getStatus(),
                product.getTags().stream()
                        .map(Tag::getId)
                        .collect(Collectors.toSet()),
                thumbnailImg
        );
    }
    public ProductDetailResponse toProductDetailResponse(Product product){
        return new ProductDetailResponse(
                product.getId(),
                product.getName(),
                product.getUnitPrice(),
                product.getOptions().stream().map(this::toProductOptionResponse).toList(),
                product.getActiveSizes().stream().map(this::toProductSizeResponse).toList(),
                product.getTags().stream().map(this::toTagResponse).toList(),
                product.getImages().stream().map(this::toProductImageResponse).toList(),
                product.getDescription(),
                product.getStatus()

        );
    }


    public CreateProductResponse toCreateProductResponse(Product product){
        return new CreateProductResponse(
                product.getId(),
                product.getName(),
                product.getUnitPrice(),
                product.getOptions().stream().map(this::toProductOptionResponse).toList(),
                product.getSizes().stream().map(this::toProductSizeResponse).toList(),
                product.getTags().stream().map(this::toTagResponse).toList(),
                product.getImages().stream().map(this::toProductImageResponse).toList()

        );
    }



    public ProductOptionResponse toProductOptionResponse(ProductOption option){
        return new ProductOptionResponse(
                option.getId(),
                option.getName(),
                option.getIsRequire(),
                option.getItems().stream().map(this::toProductOptionItemResponse).toList()


        );
    }
    public ProductOptionItemResponse toProductOptionItemResponse(ProductOptionItem optionItem){
        return new ProductOptionItemResponse(
                optionItem.getId(),
                optionItem.getName()
        );
    }
    public ProductSizeResponse toProductSizeResponse(ProductSize size){
        return new ProductSizeResponse(
                size.getId(),
                size.getSizeName(),
                size.getAdditionPrice(),
                size.getProductIngredients().stream().map(this::toProductIngredientResponse).toList()
        );
    }

    public ProductIngredientResponse toProductIngredientResponse(ProductIngredient ingredient){
        return new ProductIngredientResponse(
                ingredient.getId(),
                ingredientMapper.toIngredientDto(ingredient.getIngredient()),
                ingredient.getQuantity().doubleValue()

        );
    }

    public ProductImageResponse toProductImageResponse(ProductImage productImage){
        return new ProductImageResponse(
                productImage.getId(),
                storageUrlService.getPublicUrl(productImage.getObjectKey()),
                productImage.getDisplayOrder().intValue()

        );
    }


//    public ProductResponse toProductResponseSimplified(Product product) {
//
//    }
}
