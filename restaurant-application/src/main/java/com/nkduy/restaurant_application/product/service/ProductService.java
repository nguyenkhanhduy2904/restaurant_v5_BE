package com.nkduy.restaurant_application.product.service;

import com.nkduy.restaurant_application.branch.service.BranchProductService;
import com.nkduy.restaurant_application.image.service.StorageUrlService;
import com.nkduy.restaurant_application.image.service.UploadImageService;
import com.nkduy.restaurant_application.ingredient.entity.Ingredient;
import com.nkduy.restaurant_application.ingredient.repository.IngredientRepository;
import com.nkduy.restaurant_application.mapper.ProductMapper;
import com.nkduy.restaurant_application.order2.entity.OrderStatus;
import com.nkduy.restaurant_application.order2.repository.Order2Repository;
import com.nkduy.restaurant_application.product.dto.request.*;
import com.nkduy.restaurant_application.product.dto.request.newpackage.CreateProductRequest;
import com.nkduy.restaurant_application.product.dto.request.newpackage.dtorequest.ProductIngredientRequest;
import com.nkduy.restaurant_application.product.dto.request.newpackage.dtorequest.ProductOptionItemRequest;
import com.nkduy.restaurant_application.product.dto.request.newpackage.dtorequest.ProductOptionRequest;
import com.nkduy.restaurant_application.product.dto.request.newpackage.dtorequest.ProductSizeRequest;
import com.nkduy.restaurant_application.product.dto.response.*;
import com.nkduy.restaurant_application.product.entity.*;
import com.nkduy.restaurant_application.product.repository.ProductImageRepository;
import com.nkduy.restaurant_application.product.repository.ProductIngredientRepository;
import com.nkduy.restaurant_application.product.repository.ProductRepository;
import com.nkduy.restaurant_application.product.repository.TagRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;
    private final TagRepository tagRepository;
    private final ProductImageRepository productImageRepository;
    private final IngredientRepository ingredientRepository;
    private final ProductMapper productMapper;
    private final ProductIngredientRepository productIngredientRepository;

    private final BranchProductService branchProductService;
    private final ProductIngredientService productIngredientService;

    private final UploadImageService uploadImageService;
    private final StorageUrlService storageUrlService;

    private final Order2Repository order2Repository;



    @Transactional
    public CreateProductResponse createProduct(CreateProductRequest request) {

        //get tags
        List<Tag> foundTags = tagRepository.findAllById(request.tagIds());

        if(foundTags.size() != request.tagIds().size()){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more tags not found");
        }

        //create product entity
        Product product = Product.builder()

                .name(request.name())
                .unitPrice(request.unitPrice())
                .description(request.desc())
                        .tags(new HashSet<>(foundTags))
                .build();

        //create product options
        List<ProductOption> options = request.options().stream().map(productOptionRequest -> buildProductOption(product,productOptionRequest)).toList();
        product.setOptions(options);

        //create product sizes
        List<ProductSize> sizes = request.sizes().stream().map(productSizeRequest -> buildProductSize(product,productSizeRequest)).toList();
        product.setSizes(sizes);

        //create product images
        product.setImages(buildProductImages(product, request.uploadIds()));


        Product saved =  productRepository.save(product);

        return productMapper.toCreateProductResponse(saved);
    }

    public ProductOption buildProductOption(Product product,ProductOptionRequest request){

        ProductOption option = ProductOption.builder()

                .product(product)
                .name(request.name())
                .isRequire(request.isRequired())
                .build();
        List<ProductOptionItem> items = request.optionItems().stream().map(productOptionItemRequest -> buildProductOptionItem(option,productOptionItemRequest)).toList();


        option.setItems(items);
        return option;
        
    }

    public ProductOptionItem buildProductOptionItem(ProductOption option,ProductOptionItemRequest request){

        return ProductOptionItem.builder()
                .name(request.name())
                .option(option)
                .build();
    }


    public ProductSize buildProductSize(Product product, ProductSizeRequest request){
        ProductSize size = ProductSize.builder()

                .sizeName(request.name())
                .additionPrice(request.additionalPrice())
                .product(product)
                .build();

        List<ProductIngredient> ingredients = request.ingredients().stream().map(productIngredientRequest -> buildProductIngredient(size,productIngredientRequest)).toList();
        size.setProductIngredients(ingredients);
        return size;
    }



    public ProductIngredient buildProductIngredient(ProductSize productSize, ProductIngredientRequest request){
        Ingredient ingredient = ingredientRepository.findById(request.ingredientId()).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ingredient not found"));

        return ProductIngredient.builder()

                .ingredient(ingredient)
                .quantity(request.quantity())
                .productSize(productSize)
                .build();
    }


    public List<ProductImage> buildProductImages(Product product, Map<Integer, String> uploadIds ){
        List<ProductImage> images = new ArrayList<>();
        for (Map.Entry<Integer, String> entry : uploadIds.entrySet()) {
            String objectKey = uploadImageService.getImageObjectKey(entry.getValue());
            ProductImage productImage = ProductImage.builder()

                    .displayOrder(Long.valueOf(entry.getKey()))

                    .product(product)
                    .objectKey(objectKey)
                    .build();
            images.add(productImage);

        }
        return images;

    }




//    @Transactional
//    public ProductResponse createProduct(CreateProductRequest request) {
//        //validate tags
//        List<Tag> foundTags = tagRepository.findAllById(request.tagIds());
//
//        if(foundTags.size() != request.tagIds().size()){
//            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more tags not found");
//        }
//
//        //validate ingredients
//        List<Ingredient> ingredients = ingredientRepository.findAllById(request.ingredientMap().keySet());
//        if(ingredients.size() != request.ingredientMap().size()){
//            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more ingredients not found");
//        }
//
//        //create product
//        Product newProduct = Product.builder()
//                .name(request.name())
//                .unitPrice(request.unitPrice())
//                .description(request.description())
//                .tags(new HashSet<>(foundTags))
//                .build();
//        Product savedProduct = productRepository.save(newProduct);
//
//
//
//        //create product ingredients
//        List<ProductIngredient> rs = new ArrayList<>();
//
//        for(Ingredient i : ingredients ){
//            Double qty = request.ingredientMap().get(i.getId());
//            ProductIngredient productIngredient = ProductIngredient.builder()
//
//                    .ingredient(i)
//                    .product(savedProduct)
//                    .quantity(BigDecimal.valueOf(qty))
//                    .build();
//
//            rs.add(productIngredient);
//
//        }
//        productIngredientRepository.saveAll(rs);
//
//
//        //create product images
//        List<ProductImage> images = new ArrayList<>();
//        if(request.images() != null){
//
//            List<Upload> uploads = uploadImageService.getUploads(
//                    request.images().values().stream().toList());
//
//            Map<String, Upload> uploadMap = uploads.stream()
//                    .collect(Collectors.toMap(Upload::getId, Function.identity()));
//
//            for (Map.Entry<Integer, String> entry : request.images().entrySet()) {
//
//                Upload upload = uploadMap.get(entry.getValue());
//
//                ProductImage productImage = ProductImage.builder()
//                        .objectKey(upload.getObjectKey())
//                        .displayOrder(Long.valueOf(entry.getKey()))
//                        .product(savedProduct)
//                        .build();
//
//                images.add(productImage);
//
//                // Change upload voucherStatus
//                uploadImageService.changeUploadStatus(upload, UploadStatus.ATTACHED);
//
//
//            }
//            productImageRepository.saveAll(images);
//        }
//        return productMapper.toProductResponse(savedProduct, request.images(), productIngredientService.getProductIngredients(savedProduct));
//
//
//    }

    @Transactional
    public TagResponse createTag(CreateTagRequest request) {

        String name = request.name().toLowerCase(Locale.ROOT);

        if(tagRepository.existsByName(name)){
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Tag already exists");
        }
        Tag newTag = Tag.builder()
                .name(name)
                .build();
        return productMapper.toTagResponse(tagRepository.save(newTag));
    }

    public Page<TagResponse> getAllTags(String name, Pageable pageable) {
        Page<Tag> ls;
        if(name==null|| name.isBlank()){
            ls = tagRepository.findAll(pageable);
        }
        else{
            ls = tagRepository.findByNameContainingIgnoreCase(name, pageable);
        }
        return ls.map(productMapper::toTagResponse);


    }

    @Transactional
    public TagResponse updateTag(String id, UpdateTagRequest request) {
        Tag tag = tagRepository.findById(id).orElseThrow(()-> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tag not found"));
        if(request.name() != null && !request.name().isBlank()){
            tag.setName(request.name().toLowerCase(Locale.ROOT));
        }
        if (request.status() != null) {
            tag.setStatus(request.status());
        }
        return productMapper.toTagResponse(tagRepository.save(tag));
    }


    @Transactional(readOnly = true)
    public Page<ProductSummaryResponse> getProductList(
            String name,
            Set<String> tagIds,
            boolean matchAllTags,
            Pageable pageable
    ) {
        if (name != null && name.isBlank()) {
            name = null;
        }

        if (tagIds != null && tagIds.isEmpty()) {
            tagIds = null;
        }

        Page<Product> products;

        if (matchAllTags) {
            products = productRepository.findProductsMatchingAllTags(
                    name, tagIds, tagIds == null ? 0 : tagIds.size(), pageable
            );
        } else {
            products = productRepository.findProductsMatchingAnyTag(
                    name, tagIds, pageable
            );
        }
        return products.map(product -> {
            String thumbnailUrl = productImageRepository
                    .findFirstByProductIdOrderByDisplayOrderAsc(product.getId())
                    .map(ProductImage::getObjectKey)
                    .map(storageUrlService::getPublicUrl)
                    .orElse(null);

            return productMapper.toProductSummaryResponse(
                    product,
                    thumbnailUrl
            );
        });


    }

//    @Transactional
//    public ProductResponse updateProduct(String id, UpdateProductRequest request) {
//        Product product = productRepository.findById(id)
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
//
//
//        if (request.name() != null && !request.name().isBlank()) {
//            product.setName(request.name().trim());
//        }
//        if (request.description() != null) {
//            product.setDescription(request.description().trim()); // allows clearing it
//        }
//        if (request.unitPrice() != null) {
//            product.setUnitPrice(request.unitPrice());
//        }
//        if (request.voucherStatus() != null) {
//            product.setStatus(request.voucherStatus());
//        }
//        if(request.availableAtEveryBranch() != null || request.excludedBranchIds() != null){
//            if (request.availableAtEveryBranch() == null) {
//                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
//                        "availableAtEveryBranch is required when excludedBranchIds is sent");
//            }
//            branchProductService.syncForProduct(product, request.availableAtEveryBranch(), request.excludedBranchIds());
//
//        }
//
//        if (request.tagIds() != null) {
//            List<Tag> tags = tagRepository.findAllById(request.tagIds());
//            if (tags.size() != request.tagIds().size()) {
//                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more tags not found");
//            }
//            product.setTags(new HashSet<>(tags));
//        }
//
//        if (request.ingredientMap() != null) {
//           productIngredientService.syncProductIngredients(product, request.ingredientMap());
//        }
//
//        Product saved = productRepository.save(product);
//
//
//
//        return productMapper.toProductResponse(saved, null, productIngredientService.getProductIngredients(saved));
//    }
//
//
//    public ProductResponse getProductById(String id) {
//        Product product = productRepository.findById(id)
//                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
//
//        Map<Integer, String> imageUrls = productImageRepository
//                .findAllByProductIdOrderByDisplayOrderAsc(product.getId())
//                .stream()
//                .collect(Collectors.toMap(
//                        image -> image.getDisplayOrder().intValue(),
//                        image -> storageUrlService.getPublicUrl(image.getObjectKey()),
//                        (a, b) -> a,
//                        LinkedHashMap::new
//                ));
//        return productMapper.toProductResponse(product, imageUrls, productIngredientService.getProductIngredients(product));
//    }


    @Transactional(readOnly = true)
    public List<TagResponse> getTagList(TagListRequest request) {
        return tagRepository.findAllById(request.tagIds())
                .stream()
                .map(productMapper::toTagResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductDetailResponse getProductById(String id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        return productMapper.toProductDetailResponse(product);
    }

    @Transactional(readOnly = true)
    public Page<ProductSummaryResponse> getBestSeller(Pageable pageable, Instant from, Instant to) {
        Page<Product> products;
        if (from == null || to == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "from and to must be provided");
        }
        products = productRepository.findBestSellingProducts(from, to, OrderStatus.COMPLETED, pageable);
        return products.map(product -> {
            String thumbnailUrl = productImageRepository
                    .findFirstByProductIdOrderByDisplayOrderAsc(product.getId())
                    .map(ProductImage::getObjectKey)
                    .map(storageUrlService::getPublicUrl)
                    .orElse(null);

            return productMapper.toProductSummaryResponse(
                    product,
                    thumbnailUrl
            );
        });
    }

    @Transactional(readOnly = true)
    public Page<ProductSummaryResponse> getNewArrival(
            Pageable pageable,
            Integer fromLastDays
    ) {
        if (fromLastDays == null || fromLastDays <= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "fromLastDays must be greater than 0"
            );
        }

        Instant from = Instant.now().minus(fromLastDays, ChronoUnit.DAYS);

        Page<Product> products = productRepository.findNewArrivals(
                from,
                pageable
        );

        return products.map(product -> {
            String thumbnailUrl = productImageRepository
                    .findFirstByProductIdOrderByDisplayOrderAsc(product.getId())
                    .map(ProductImage::getObjectKey)
                    .map(storageUrlService::getPublicUrl)
                    .orElse(null);

            return productMapper.toProductSummaryResponse(
                    product,
                    thumbnailUrl
            );
        });
    }


    @Transactional
    public ProductDetailResponse updateMetaData(String productId, ProductMetaData request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        Set<String> tagIds = new HashSet<>(request.tagIds());
        List<Tag> tags = tagRepository.findAllById(tagIds);
        if (tags.size() != tagIds.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "One or more tags not found");
        }

        product.setName(request.name());
        product.setDescription(request.description());
        product.setUnitPrice(request.unitPrice());
        product.setStatus(request.status());
        product.getTags().clear();
        product.getTags().addAll(tags);

        return productMapper.toProductDetailResponse(product); // no save() needed
    }

    @Transactional
    public ProductDetailResponse updateProductOptions(String productId, @Valid UpdateProductOptionRequest request) {

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        product.getOptions().clear();
        request.options().forEach(dto ->
                product.getOptions().add(buildProductOption(product, dto)));

        productRepository.flush();
        return productMapper.toProductDetailResponse(product);

    }

    @Transactional
    public ProductDetailResponse updateProductSize(String productId, UpdateProductSizeRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        product.getActiveSizes().forEach(size -> size.setActive(false));

        request.sizes().forEach(dto ->
                product.getSizes().add(buildProductSize(product, dto)));

        productRepository.flush();
        return productMapper.toProductDetailResponse(product);
    }

    @Transactional
    public ProductDetailResponse updateProductImage(String productId, UpdateProductImageRequest request) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        Map<String, ProductImage> old = product.getImages().stream()
                .collect(Collectors.toMap(ProductImage::getId, Function.identity()));

        Map<Integer, String> newUploads = new HashMap<>();

        request.uploadIds().forEach((order, value) -> {
            ProductImage existing = old.remove(value);
            if (existing != null) {
                existing.setDisplayOrder(Long.valueOf(order));
            } else {
                newUploads.put(order, value); // not a current image, so it's an upload
            }
        });

        product.getImages().removeAll(old.values());
        product.getImages().addAll(buildProductImages(product, newUploads)); // your method

        productRepository.flush();
        return productMapper.toProductDetailResponse(product);
    }
}
