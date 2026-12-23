package com.nkduy.restaurant_application.voucher2;

import com.nkduy.restaurant_application.auth.service.JwtService;
import com.nkduy.restaurant_application.config.security.GlobalExceptionHandler;
import com.nkduy.restaurant_application.config.security.JwtAuthFilter;
import com.nkduy.restaurant_application.config.security.SecurityConfig;
import com.nkduy.restaurant_application.mapper.Voucher2Mapper;
import com.nkduy.restaurant_application.pricing.strategy.DeliveryFlatDiscountUnderKmStrategy;
import com.nkduy.restaurant_application.pricing.strategy.OrderPercentageDiscountStrategy;
import com.nkduy.restaurant_application.pricing.strategy.VoucherStrategyFactory;
import com.nkduy.restaurant_application.user.entity.User;
import com.nkduy.restaurant_application.user.repository.UserRepository;
import com.nkduy.restaurant_application.voucher.service.pricing.model.VoucherType;
import com.nkduy.restaurant_application.voucher2.controller.Voucher2Controller;
import com.nkduy.restaurant_application.voucher2.entity.OrderVoucher;
import com.nkduy.restaurant_application.voucher2.entity.VoucherTarget;
import com.nkduy.restaurant_application.voucher2.repository.UserVoucherRepository;
import com.nkduy.restaurant_application.voucher2.repository.VoucherRepository;
import com.nkduy.restaurant_application.voucher2.service.Voucher2Service;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockServletContext;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.context.annotation.AnnotatedBeanDefinitionReader;
import org.springframework.web.context.support.GenericWebApplicationContext;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/**
 * Creating, listing and switching vouchers, through the real security config, JWT filter,
 * controller, service and pricing strategies. Only the repositories are mocked,
 * so no database or running server is needed.
 */
class Voucher2EndpointTest {

    // A key used only by this test to sign tokens.
    private static final String SECRET = "dm91Y2hlci10ZXN0LXNlY3JldC0wMTIzNDU2Nzg5LWFiY2RlZg==";
    private static final String CREATE = "/api/v1/voucher2/create";
    private static final String LIST = "/api/v1/voucher2/vouchers";

    private final VoucherRepository vouchers = mock(VoucherRepository.class);
    private final JwtService jwt = new JwtService(SECRET, 60_000);
    private final JsonMapper json = JsonMapper.builder().build();

    private GenericWebApplicationContext context;
    private MockMvc mvc;

    // The web and security setup the test application starts with.
    @Configuration
    @EnableWebMvc
    @EnableWebSecurity
    static class Web implements WebMvcConfigurer {
        @Override
        public void addArgumentResolvers(
                List<org.springframework.web.method.support.HandlerMethodArgumentResolver> resolvers) {
            resolvers.add(new org.springframework.data.web.PageableHandlerMethodArgumentResolver());
        }
    }

    // Runs before every test: builds a small app with the database replaced by fakes (mocks).
    @BeforeEach
    void setUp() {
        Voucher2Service service = new Voucher2Service(
                vouchers,
                mock(UserVoucherRepository.class),
                mock(UserRepository.class),
                new Voucher2Mapper(),
                new VoucherStrategyFactory(List.of(
                        new OrderPercentageDiscountStrategy(json),
                        new DeliveryFlatDiscountUnderKmStrategy(json))),
                json);

        context = new GenericWebApplicationContext();
        context.setServletContext(new MockServletContext());
        new AnnotatedBeanDefinitionReader(context).register(Web.class, SecurityConfig.class);
        context.registerBean(JwtAuthFilter.class, () -> new JwtAuthFilter(jwt));
        context.registerBean(Voucher2Controller.class, () -> new Voucher2Controller(service));
        context.registerBean(GlobalExceptionHandler.class);
        context.refresh();

        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();

        when(vouchers.save(any())).thenAnswer(call -> call.getArgument(0));
        when(vouchers.findAll(any(Pageable.class))).thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));
    }

    // Runs after every test: shuts the small app down.
    @AfterEach
    void tearDown() {
        context.close();
    }

    // ---- who may call ----

    // Without signing in, nothing can be created or listed.
    @Test
    void callerWithoutTokenGets401() throws Exception {
        assertResponse(create(null, percentage()), 401, "Sign in required");
        assertEquals(401, list(null).status());
        verify(vouchers, never()).save(any());
    }

    // A token that has expired or is fake counts as not signed in.
    @Test
    void expiredOrForgedTokenGets401() throws Exception {
        String expired = token(new JwtService(SECRET, -1_000), "ADMIN");

        assertEquals(401, create(expired, percentage()).status());
        assertEquals(401, create("not-a-token", percentage()).status());
        verify(vouchers, never()).save(any());
    }

    // Signed in, but the role is not admin.
    @Test
    void customerAndStaffGet403() throws Exception {
        for (String role : List.of("CUSTOMER", "STAFF")) {
            assertResponse(create(token(jwt, role), percentage()), 403, "Access denied");
            assertEquals(403, list(token(jwt, role)).status());
        }
        verify(vouchers, never()).save(any());
    }

    // The normal, successful case.
    @Test
    void adminCanCreateAndList() throws Exception {
        assertEquals(201, create(admin(), percentage()).status());
        assertEquals(201, create(admin(), delivery()).status());
        assertEquals(200, list(admin()).status());
    }

    // ---- what is accepted ----

    // Extra spaces around the name and code are removed before saving.
    @Test
    void nameAndCodeAreTrimmed() throws Exception {
        Result result = create(admin(), with(percentage(), "voucherName", "  Lunch  ", "code", " LUNCH10 "));

        assertEquals(201, result.status());
        Map<?, ?> data = (Map<?, ?>) result.body().get("data");
        assertEquals("Lunch", data.get("voucherName"));
        assertEquals("LUNCH10", data.get("voucherCode"));
    }

    // Missing or too long text, and a claim limit of zero or nothing.
    @Test
    void badNameCodeOrClaimLimitIsRejected() throws Exception {
        rejects(with(percentage(), "voucherName", "   "), "Voucher name is required");
        rejects(with(percentage(), "code", null), "Voucher code is required");
        rejects(with(percentage(), "code", "x".repeat(256)), "Voucher code must be at most 255 characters");
        rejects(with(percentage(), "maxClaim", null), "Max claim must be greater than 0");
        rejects(with(percentage(), "maxClaim", 0), "Max claim must be greater than 0");
    }

    // Only priced types are allowed, each with its own target.
    @Test
    void unsupportedTypeOrWrongTargetIsRejected() throws Exception {
        rejects(with(percentage(), "voucherType", "FIXED_OFF_ORDER"), "Unsupported voucher type");
        rejects(with(percentage(), "voucherType", null), "Unsupported voucher type");
        rejects(with(percentage(), "voucherType", "NOPE"), "Malformed request body");
        rejects(with(percentage(), "voucherTarget", "DELIVERY"), "Target does not match the voucher type");
        rejects(with(delivery(), "voucherTarget", "ORDER"), "Target does not match the voucher type");
    }

    // Values outside what the pricing rule accepts.
    @Test
    void badParametersAreRejected() throws Exception {
        rejects(with(percentage(), "params", null), "Voucher parameters are required");
        rejects(with(percentage(), "params", Map.of()), "Percentage must be greater than 0 and at most 100");
        rejects(with(percentage(), "params", Map.of("percentage", 101)),
                "Percentage must be greater than 0 and at most 100");
        rejects(with(percentage(), "params", Map.of("percentage", "abc")), "Invalid voucher parameters");
        rejects(with(delivery(), "params", Map.of("km", 30, "discountAmount", 1000)), "Km must be less than 20");
    }

    // Missing, past or reversed dates.
    @Test
    void badDatesAreRejected() throws Exception {
        Instant now = Instant.now();

        rejects(with(percentage(), "startAt", null), "Start date and end date are required");
        rejects(with(percentage(), "startAt", now.minus(1, ChronoUnit.HOURS).toString()),
                "Start date must be in the future");
        rejects(with(percentage(), "endAt", now.toString()), "Start date must be before end date");
    }

    // Two vouchers cannot share a code.
    @Test
    void usedCodeGets409() throws Exception {
        when(vouchers.findByCode("SAVE10")).thenReturn(Optional.of(new OrderVoucher()));

        assertResponse(create(admin(), with(percentage(), "code", " SAVE10 ")), 409,
                "Voucher code already exists");
        verify(vouchers, never()).save(any());
    }

    // ---- switching a voucher on or off ----

    // Switching off and on again changes the status and leaves the other fields alone.
    @Test
    void adminCanSwitchStatusAndNothingElseChanges() throws Exception {
        OrderVoucher voucher = OrderVoucher.builder()
                .id("v1").name("Lunch").code("LUNCH10")
                .discountType(VoucherType.PERCENTAGE_OFF_ORDER).target(VoucherTarget.ORDER)
                .build();
        when(vouchers.findById("v1")).thenReturn(Optional.of(voucher));

        for (String status : List.of("INACTIVE", "ACTIVE")) {
            Result result = setStatus(admin(), "v1", status);

            assertEquals(200, result.status());
            assertEquals(status, ((Map<?, ?>) result.body().get("data")).get("voucherStatus"));
            assertEquals(status, voucher.getStatus());
        }
        assertEquals("Lunch", voucher.getName());
        assertEquals("LUNCH10", voucher.getCode());
    }

    // Any other value, or no value, is refused.
    @Test
    void unknownStatusIsRejected() throws Exception {
        for (String status : new String[]{"DELETED", "inactive", "", null}) {
            assertResponse(setStatus(admin(), "v1", status), 400, "Status must be ACTIVE or INACTIVE");
        }
        verify(vouchers, never()).save(any());
    }

    @Test
    void unknownVoucherGets404() throws Exception {
        assertResponse(setStatus(admin(), "missing", "INACTIVE"), 404, "Voucher not found");
    }

    // The same admin-only rule as create and list.
    @Test
    void onlyAdminCanSwitchStatus() throws Exception {
        assertEquals(401, setStatus(null, "v1", "INACTIVE").status());
        assertEquals(403, setStatus(token(jwt, "CUSTOMER"), "v1", "INACTIVE").status());
        assertEquals(403, setStatus(token(jwt, "STAFF"), "v1", "INACTIVE").status());
        verify(vouchers, never()).save(any());
    }

    // ---- helpers ----

    // Sends the status change request, the same way the app would.
    private Result setStatus(String token, String voucherId, String status) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("status", status);
        var request = patch("/api/v1/voucher2/" + voucherId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(body));
        return send(request, token);
    }


    // What came back: the HTTP status code and the JSON body.
    private record Result(int status, Map<?, ?> body) {
    }

    // Sends the create request. A null token means not signed in.
    private Result create(String token, Map<String, Object> body) throws Exception {
        var request = post(CREATE)
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(body));
        return send(request, token);
    }

    private Result list(String token) throws Exception {
        return send(get(LIST), token);
    }

    // Adds the token, sends the request and reads the reply.
    private Result send(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request,
                        String token) throws Exception {
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        var response = mvc.perform(request).andReturn().getResponse();
        String content = response.getContentAsString();
        Map<?, ?> body = content.isBlank() ? Map.of() : json.readValue(content, Map.class);
        return new Result(response.getStatus(), body);
    }

    // Expects a 400 with this message, and that nothing was saved.
    private void rejects(Map<String, Object> body, String message) throws Exception {
        assertResponse(create(admin(), body), 400, message);
        verify(vouchers, never()).save(any());
    }

    private void assertResponse(Result result, int status, String message) {
        assertEquals(status, result.status(), () -> "body: " + result.body());
        assertEquals(message, result.body().get("message"));
    }

    private String admin() {
        return token(jwt, "ADMIN");
    }

    // Makes a real signed token for the given role.
    private String token(JwtService issuer, String role) {
        User user = mock(User.class);
        when(user.getId()).thenReturn("user-1");
        when(user.getRole()).thenReturn(role);
        return issuer.generateToken(user);
    }

    // A valid percentage voucher request.
    private Map<String, Object> percentage() {
        return voucher("PERCENTAGE_OFF_ORDER", "ORDER", Map.of("percentage", 10));
    }

    // A valid delivery voucher request.
    private Map<String, Object> delivery() {
        return voucher("DELIVERY_FLAT_DISCOUNT_UNDER_KM", "DELIVERY",
                Map.of("km", 5, "discountAmount", 15000));
    }

    // The fields every create request has; the dates are in the near future.
    private Map<String, Object> voucher(String type, String target, Map<String, Object> params) {
        Instant start = Instant.now().plus(10, ChronoUnit.MINUTES);
        Map<String, Object> body = new HashMap<>();
        body.put("voucherName", "Test voucher");
        body.put("voucherType", type);
        body.put("voucherTarget", target);
        body.put("code", "SAVE10");
        body.put("startAt", start.toString());
        body.put("endAt", start.plus(1, ChronoUnit.DAYS).toString());
        body.put("maxClaim", 5);
        body.put("params", params);
        return body;
    }

    /** A copy of {@code body} with the given key and value pairs replaced. */
    private Map<String, Object> with(Map<String, Object> body, Object... changes) {
        Map<String, Object> copy = new HashMap<>(body);
        for (int i = 0; i < changes.length; i += 2) {
            copy.put((String) changes[i], changes[i + 1]);
        }
        return copy;
    }
}
