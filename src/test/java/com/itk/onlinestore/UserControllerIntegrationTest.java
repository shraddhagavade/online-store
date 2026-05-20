package com.itk.onlinestore;

import com.itk.onlinestore.entity.Order;
import com.itk.onlinestore.entity.OrderStatus;
import com.itk.onlinestore.entity.User;
import com.itk.onlinestore.repository.OrderRepository;
import com.itk.onlinestore.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    @BeforeEach
    void setUp() {
        orderRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void shouldReturnUsersWithoutOrdersInSummaryView() throws Exception {
        User user = new User();
        user.setName("Shraddha");
        user.setEmail("shraddha@example.com");
        user.setIdentifier("USR-1001");
        User savedUser = userRepository.save(user);

        Order order = new Order();
        order.setProducts(List.of("Laptop", "Mouse"));
        order.setOrderTotal(new BigDecimal("54999.99"));
        order.setStatus(OrderStatus.CREATED);
        order.setUser(savedUser);
        orderRepository.save(order);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(savedUser.getId()))
                .andExpect(jsonPath("$[0].name").value("Shraddha"))
                .andExpect(jsonPath("$[0].orders").doesNotExist());
    }

    @Test
    void shouldReturnUserWithOrdersInDetailsView() throws Exception {
        User user = new User();
        user.setName("Ananya");
        user.setEmail("ananya@example.com");
        user.setIdentifier("USR-1002");
        User savedUser = userRepository.save(user);

        Order order = new Order();
        order.setProducts(List.of("Phone", "Case"));
        order.setOrderTotal(new BigDecimal("18999.00"));
        order.setStatus(OrderStatus.SHIPPED);
        order.setUser(savedUser);
        orderRepository.save(order);

        mockMvc.perform(get("/api/users/{id}", savedUser.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Ananya"))
                .andExpect(jsonPath("$.orders[0].products[0]").value("Phone"))
                .andExpect(jsonPath("$.orders[0].status").value("SHIPPED"));
    }

    @Test
    void shouldCreateUserAndOrder() throws Exception {
        String userResponse = mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Rahul",
                                  "email": "rahul@example.com",
                                  "identifier": "USR-1003"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn()
                .getResponse()
                .getContentAsString();

        long userId = JsonTestUtils.extractId(userResponse);

        mockMvc.perform(post("/api/users/{userId}/orders", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "products": ["Keyboard", "Monitor"],
                                  "orderTotal": 12345.50,
                                  "status": "PROCESSING"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.products[1]").value("Monitor"))
                .andExpect(jsonPath("$.status").value("PROCESSING"));
    }

    @Test
    void shouldRejectInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Invalid User",
                                  "email": "not-an-email",
                                  "identifier": "USR-1004"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("email: Email must be valid"));
    }
}
