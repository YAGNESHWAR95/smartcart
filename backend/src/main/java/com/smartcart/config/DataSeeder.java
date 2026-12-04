package com.smartcart.config;

import com.smartcart.category.document.Category;
import com.smartcart.category.repository.CategoryRepository;
import com.smartcart.product.document.Product;
import com.smartcart.product.repository.ProductRepository;
import com.smartcart.user.document.Role;
import com.smartcart.user.document.User;
import com.smartcart.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@ConditionalOnProperty(name = "smartcart.seed.enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataSeeder(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            ProductRepository productRepository,
            PasswordEncoder passwordEncoder,
            @Value("${smartcart.seed.admin-email:admin@smartcart.com}") String adminEmail,
            @Value("${smartcart.seed.admin-password:Admin@12345}") String adminPassword) {
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    public void run(String... args) {
        try {
            seedUsers();
            seedCatalog();
        } catch (Exception ex) {
            log.warn("Sample data seeding skipped or failed (check MongoDB connection): {}", ex.getMessage());
        }
    }

    private void seedUsers() {
        String normalizedAdminEmail = adminEmail.trim().toLowerCase();
        if (!userRepository.existsByEmailIgnoreCase(normalizedAdminEmail)) {
            userRepository.save(new User(
                    "SmartCart Admin",
                    normalizedAdminEmail,
                    passwordEncoder.encode(adminPassword),
                    Role.ADMIN
            ));
            log.info("Seeded default admin account: {}", normalizedAdminEmail);
        }

        String demoCustomerEmail = "customer@smartcart.com";
        if (!userRepository.existsByEmailIgnoreCase(demoCustomerEmail)) {
            userRepository.save(new User(
                    "Aarav Sharma",
                    demoCustomerEmail,
                    passwordEncoder.encode("Customer@123"),
                    Role.CUSTOMER
            ));
            log.info("Seeded demo customer account: {}", demoCustomerEmail);
        }
    }

    private void seedCatalog() {
        if (categoryRepository.count() > 0 || productRepository.count() > 0) {
            return;
        }

        Category electronics = categoryRepository.save(new Category(
                "Electronics",
                "Smartphones, tablets, and everyday personal tech devices.",
                true
        ));
        Category laptops = categoryRepository.save(new Category(
                "Laptops & Accessories",
                "Laptops, mice, keyboards, USB-C hubs, and workspace gear.",
                true
        ));
        Category audio = categoryRepository.save(new Category(
                "Audio & Wearables",
                "Wireless headphones, earbuds, Bluetooth speakers, and smartwatches.",
                true
        ));
        Category homeOffice = categoryRepository.save(new Category(
                "Home & Office",
                "Ergonomic chairs, desk lamps, stands, and home office essentials.",
                true
        ));
        Category bags = categoryRepository.save(new Category(
                "Travel & Bags",
                "Laptop backpacks, sleeves, and commuter bags.",
                true
        ));

        List<Product> sampleProducts = List.of(
                new Product(
                        "SmartSound Pro Wireless Headphones",
                        "Over-ear Bluetooth 5.3 wireless headphones with Active Noise Cancellation, 40-hour battery life, fast USB-C charging, and dual-device pairing.",
                        new BigDecimal("2499.00"),
                        45,
                        "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80",
                        audio.getId(),
                        true,
                        true
                ),
                new Product(
                        "AirPulse Wireless Earbuds",
                        "Compact TWS Bluetooth 5.3 earbuds with environmental noise cancellation, IPX5 water resistance, and 28-hour total playback with charging case.",
                        new BigDecimal("1499.00"),
                        60,
                        "https://images.unsplash.com/photo-1590658268037-6bf12165a8df?auto=format&fit=crop&w=800&q=80",
                        audio.getId(),
                        true,
                        true
                ),
                new Product(
                        "ProGlide Silent Wireless Mouse",
                        "Ergonomic 2.4GHz and Bluetooth dual-mode wireless mouse with adjustable 800-2400 DPI optical sensor, silent clicks, and rechargeable battery.",
                        new BigDecimal("1199.00"),
                        80,
                        "https://images.unsplash.com/photo-1527864550417-7fd91fc51a46?auto=format&fit=crop&w=800&q=80",
                        laptops.getId(),
                        true,
                        true
                ),
                new Product(
                        "KeyCraft Compact Mechanical Keyboard",
                        "75% wireless and wired mechanical keyboard with tactile brown switches, white LED backlight, and USB-C braided cable for office and coding.",
                        new BigDecimal("3299.00"),
                        30,
                        "https://images.unsplash.com/photo-1587829741301-dc798b83add3?auto=format&fit=crop&w=800&q=80",
                        laptops.getId(),
                        false,
                        true
                ),
                new Product(
                        "UrbanShield 15.6-inch Laptop Backpack",
                        "Water-resistant commuter laptop bag fitting up to 15.6-inch laptops with padded compartment, luggage strap, and hidden anti-theft pocket.",
                        new BigDecimal("1699.00"),
                        55,
                        "https://images.unsplash.com/photo-1553062407-98eeb64c6a62?auto=format&fit=crop&w=800&q=80",
                        bags.getId(),
                        true,
                        true
                ),
                new Product(
                        "SlimGuard 14-inch Laptop Sleeve",
                        "Lightweight shock-absorbent neoprene laptop bag and sleeve with front accessory pocket for charger, mouse, and cables.",
                        new BigDecimal("899.00"),
                        70,
                        "https://images.unsplash.com/photo-1622560480605-d83c853bc5c3?auto=format&fit=crop&w=800&q=80",
                        bags.getId(),
                        false,
                        true
                ),
                new Product(
                        "NovaPhone X5 5G Smartphone (128GB)",
                        "6.5-inch 120Hz AMOLED display, 50MP OIS dual camera, 5000mAh battery with 45W fast charging, 8GB RAM, 128GB storage, 5G dual SIM.",
                        new BigDecimal("18999.00"),
                        25,
                        "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?auto=format&fit=crop&w=800&q=80",
                        electronics.getId(),
                        true,
                        true
                ),
                new Product(
                        "PixelEdge Lite Smartphone (256GB)",
                        "6.4-inch OLED display, 64MP triple camera system, 4600mAh battery with 33W charging, 8GB RAM, 256GB storage, NFC and Bluetooth 5.3.",
                        new BigDecimal("21999.00"),
                        18,
                        "https://images.unsplash.com/photo-1598327105666-5b89351aff97?auto=format&fit=crop&w=800&q=80",
                        electronics.getId(),
                        false,
                        true
                ),
                new Product(
                        "ErgoSpine Mesh Office Chair",
                        "Breathable high-back mesh office chair with adjustable lumbar support, tilt lock, pneumatic height adjustment, and 360-degree smooth casters.",
                        new BigDecimal("7499.00"),
                        15,
                        "https://images.unsplash.com/photo-1580480055273-228ff5388ef8?auto=format&fit=crop&w=800&q=80",
                        homeOffice.getId(),
                        true,
                        true
                ),
                new Product(
                        "LumiDesk LED Study & Office Lamp",
                        "Eye-care dimmable LED desk lamp with 3 color temperatures, touch controls, flexible neck, and built-in USB charging port for office desks.",
                        new BigDecimal("1299.00"),
                        40,
                        "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?auto=format&fit=crop&w=800&q=80",
                        homeOffice.getId(),
                        false,
                        true
                ),
                new Product(
                        "AeroStand Aluminum Laptop Riser",
                        "Foldable ventilated aluminum laptop stand compatible with 11 to 17-inch laptops, 6 height angles for ergonomic office posture.",
                        new BigDecimal("999.00"),
                        65,
                        "https://images.unsplash.com/photo-1527443224154-c4a3942d3acf?auto=format&fit=crop&w=800&q=80",
                        laptops.getId(),
                        false,
                        true
                ),
                new Product(
                        "FitTrack Active Smartwatch",
                        "1.75-inch HD display smartwatch with Bluetooth calling, heart-rate and SpO2 monitoring, 7-day battery life, and IP68 water resistance.",
                        new BigDecimal("2999.00"),
                        35,
                        "https://images.unsplash.com/photo-1523275335684-37898b6baf30?auto=format&fit=crop&w=800&q=80",
                        audio.getId(),
                        false,
                        true
                )
        );

        productRepository.saveAll(sampleProducts);
        log.info("Seeded {} categories and {} sample products into MongoDB.", 5, sampleProducts.size());
    }
}
