package com.nkduy.restaurant_application.product.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import com.nkduy.restaurant_application.auth.dto.ApiResponse;
import com.nkduy.restaurant_application.product.dto.request.*;
import com.nkduy.restaurant_application.product.dto.request.newpackage.CreateProductRequest;
import com.nkduy.restaurant_application.product.dto.response.*;
import com.nkduy.restaurant_application.product.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/v1/product")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;


    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create-product")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<CreateProductResponse> createProduct(@Valid @RequestBody CreateProductRequest request){
        return ApiResponse.ok(productService.createProduct(request));

    }





    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create-tag")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TagResponse> createTag(@Valid @RequestBody CreateTagRequest request){
        return ApiResponse.ok(productService.createTag(request));
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Page<ProductSummaryResponse>> getProductList(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Set<String> tagIds,
            @RequestParam(defaultValue = "false") boolean matchAllTags,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC)
            Pageable pageable
    ) {
        return ApiResponse.ok(productService.getProductList(name, tagIds, matchAllTags, pageable));
    }

    @GetMapping("/best-seller")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Page<ProductSummaryResponse>> getBestSellerProducts(
            @RequestParam Instant from,
            @RequestParam Instant to,
            @PageableDefault(
                    size = 20
            )
            Pageable pageable
            ){
        return ApiResponse.ok(productService.getBestSeller(pageable, from, to));
    }
    @GetMapping("/new-arrival")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Page<ProductSummaryResponse>> getNewArrivalProducts(
            @RequestParam(defaultValue = "14") Integer fromLastDays,
            @PageableDefault(
                    size = 20
            )
            Pageable pageable
    ){
        return ApiResponse.ok(productService.getNewArrival(pageable, fromLastDays));
    }






    @GetMapping("/{id}")
    public ApiResponse<ProductDetailResponse> getProduct(@PathVariable String id){
        return ApiResponse.ok(productService.getProductById(id));
    }




    @GetMapping("/tag")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<Page<TagResponse>> getAllTags(
            @RequestParam(required = false) String name,
            @PageableDefault(
                    size = 20,
                    sort = "name",
                    direction = Sort.Direction.ASC)
            Pageable pageable

    ){
        return ApiResponse.ok(productService.getAllTags(name, pageable));
    }

    @GetMapping("/tag/list")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<List<TagResponse>> getTags(@RequestBody TagListRequest request){
        return ApiResponse.ok(productService.getTagList(request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/tag/{id}")
    public ApiResponse<TagResponse> updateTag(@PathVariable String id, @Valid @RequestBody UpdateTagRequest request){
        return ApiResponse.ok(productService.updateTag(id, request));
    }


    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/product/{productId}/meta-data")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<ProductDetailResponse> updateProductMetaData(@PathVariable String productId,@Valid @RequestBody ProductMetaData request){
        return ApiResponse.ok(productService.updateMetaData(productId,request));

    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/product/{productId}/options")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<ProductDetailResponse>updateProductOptions(@PathVariable String productId, @Valid @RequestBody UpdateProductOptionRequest request){
        return ApiResponse.ok(productService.updateProductOptions(productId, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/product/{productId}/sizes")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<ProductDetailResponse> updateProductSizes(@PathVariable String productId, @Valid @RequestBody UpdateProductSizeRequest request){
        return ApiResponse.ok(productService.updateProductSize(productId, request));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/product/{productId}/images")
    @ResponseStatus(HttpStatus.OK)
    public ApiResponse<ProductDetailResponse> updateProductImage(@PathVariable String productId, @Valid @RequestBody UpdateProductImageRequest request){
        return ApiResponse.ok(productService.updateProductImage(productId, request));
    }









//    @PatchMapping("/{id}")
//    public ApiResponse<ProductResponse> updateProduct(@PathVariable String id, @Valid @RequestBody UpdateProductRequest request){
//
//        return ApiResponse.ok(productService.updateProduct(id, request));
//    }



}
