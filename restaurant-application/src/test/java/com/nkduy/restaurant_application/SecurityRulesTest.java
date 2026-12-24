package com.nkduy.restaurant_application;

import com.nkduy.restaurant_application.auth.controller.AuthController;
import com.nkduy.restaurant_application.auth.service.JwtService;
import com.nkduy.restaurant_application.branch.controller.BranchController;
import com.nkduy.restaurant_application.complaint.controller.ComplaintController;
import com.nkduy.restaurant_application.config.security.GlobalExceptionHandler;
import com.nkduy.restaurant_application.config.security.JwtAuthFilter;
import com.nkduy.restaurant_application.config.security.SecurityConfig;
import com.nkduy.restaurant_application.image.controller.UploadImageController;
import com.nkduy.restaurant_application.ingredient.controller.IngredientController;
import com.nkduy.restaurant_application.order2.controller.Order2Controller;
import com.nkduy.restaurant_application.product.controller.ProductController;
import com.nkduy.restaurant_application.review.controller.ReviewController;
import com.nkduy.restaurant_application.statistic.StatisticController;
import com.nkduy.restaurant_application.user.controller.UserController;
import com.nkduy.restaurant_application.vnpay.VnPayController;
import com.nkduy.restaurant_application.voucher.controller.VoucherController;
import com.nkduy.restaurant_application.voucher2.controller.Voucher2Controller;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotatedBeanDefinitionReader;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.util.ClassUtils;
import org.springframework.web.context.support.GenericWebApplicationContext;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Array;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

/**
 * Who may call each endpoint, for every controller, through the real security config.
 * Services are mocked, so no database is needed.
 */
class SecurityRulesTest {

    private static final String SECRET = "dm91Y2hlci10ZXN0LXNlY3JldC0wMTIzNDU2Nzg5LWFiY2RlZg==";

    private static final Set<String> PUBLIC = Set.of(
            "POST /api/v1/auth/register",
            "POST /api/v1/auth/login",
            "POST /api/v1/auth/refresh",
            "POST /api/v1/auth/logout",
            "POST /api/v1/auth/forgot-password",
            "GET /api/v1/auth/forgot-password",
            "GET /api/v1/review/{productId}",
            "GET /api/v1/vnpay/ipn",
            "GET /api/v1/payments/vnpay/ipn",
            "GET /api/v1/vnpay/return");

    private static final Set<String> ADMIN_ONLY = Set.of(
            "AuthController.registerAdmin",
            "AuthController.registerStaff",
            "AuthController.testEmailService",
            "BranchController.createBranch",
            "BranchController.updateBranch",
            "IngredientController.createIngredient",
            "IngredientController.updateIngredient",
            "ProductController.createProduct",
            "ProductController.createTag",
            "ProductController.updateTag",
            "ProductController.updateProductMetaData",
            "ProductController.updateProductOptions",
            "ProductController.updateProductSizes",
            "ProductController.updateProductImage",
            "StatisticController.getStatisticInfo",
            "UploadImageController.requestProductUpload",
            "UserController.getStaff",
            "UserController.updateStaff",
            "VoucherController.createOrderVoucher",
            "Voucher2Controller.createVoucher",
            "Voucher2Controller.updateStatus",
            "Voucher2Controller.getVouchers");

    private static final Set<String> ADMIN_OR_STAFF = Set.of(
            "IngredientController.importIngredient",
            "IngredientController.getBranchIngredients",
            "Order2Controller.getStaffOrderDetail",
            "Order2Controller.updateStatus",
            "Order2Controller.getBranchOrders");

    private static final List<Class<?>> CONTROLLERS = List.of(
            AuthController.class, BranchController.class, ComplaintController.class,
            UploadImageController.class, IngredientController.class, Order2Controller.class,
            ProductController.class, ReviewController.class, StatisticController.class,
            UserController.class, VnPayController.class, VoucherController.class,
            Voucher2Controller.class);

    private GenericWebApplicationContext context;
    private MockMvc mvc;

    @Configuration
    @EnableWebMvc
    static class Web implements WebMvcConfigurer {
        @Override
        public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
            resolvers.add(new PageableHandlerMethodArgumentResolver());
        }
    }

    @BeforeEach
    void setUp() {
        context = new GenericWebApplicationContext();
        context.setServletContext(new MockServletContext());
        new AnnotatedBeanDefinitionReader(context).register(Web.class, SecurityConfig.class);
        context.registerBean(JwtAuthFilter.class, () -> new JwtAuthFilter(new JwtService(SECRET, 60_000)));
        context.registerBean(GlobalExceptionHandler.class);
        CONTROLLERS.forEach(this::register);
        context.refresh();

        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
        context.close();
    }

    private <T> void register(Class<T> type) {
        context.registerBean(type, () -> {
            var constructor = type.getConstructors()[0];
            Object[] services = Arrays.stream(constructor.getParameterTypes())
                    .map(parameter -> (Object) mock(parameter))
                    .toArray();
            try {
                return type.cast(constructor.newInstance(services));
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(e);
            }
        });
    }

    // null for objects; primitives such as boolean need a real value
    private static Object[] emptyArguments(Method method) {
        return Arrays.stream(method.getParameterTypes())
                .map(type -> type.isPrimitive() ? Array.get(Array.newInstance(type, 1), 0) : null)
                .toArray();
    }

    private RequestMappingHandlerMapping mapping() {
        return context.getBean("requestMappingHandlerMapping", RequestMappingHandlerMapping.class);
    }

    @Test
    void onlyPublicEndpointsAcceptCallersWithoutToken() throws Exception {
        Set<String> open = new TreeSet<>();
        for (var info : mapping().getHandlerMethods().keySet()) {
            for (String pattern : info.getPatternValues()) {
                for (var method : info.getMethodsCondition().getMethods()) {
                    String url = pattern.replaceAll("\\{[^/]+}", "x");
                    int status = mvc.perform(request(HttpMethod.valueOf(method.name()), url))
                            .andReturn().getResponse().getStatus();
                    if (status != 401) {
                        open.add(method.name() + " " + (pattern.startsWith("/") ? pattern : "/" + pattern));
                    }
                }
            }
        }
        assertEquals(new TreeSet<>(PUBLIC), open);
    }

    @Test
    void roleLimitsMatchTheTable() throws Exception {
        for (String role : List.of("ADMIN", "STAFF", "CUSTOMER")) {
            Set<String> expected = new TreeSet<>();
            if (!role.equals("ADMIN")) expected.addAll(ADMIN_ONLY);
            if (role.equals("CUSTOMER")) expected.addAll(ADMIN_OR_STAFF);

            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                    "user-id", null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));

            Set<String> denied = new TreeSet<>();
            for (var handler : mapping().getHandlerMethods().values()) {
                Object controller = context.getBean((String) handler.getBean());
                Method method = handler.getMethod();
                try {
                    method.invoke(controller, emptyArguments(method));
                } catch (InvocationTargetException e) {
                    if (e.getCause() instanceof AccessDeniedException) {
                        denied.add(ClassUtils.getUserClass(controller).getSimpleName() + "." + method.getName());
                    }
                }
            }
            assertEquals(expected, denied, role);
        }
    }
}
