package com.proteinx.config;

import com.proteinx.model.Product;
import com.proteinx.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seedProducts(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() == 0) {
                productRepository.saveAll(List.of(
                        new Product("mango", "Mango Lassi", "20 scoops • 24g protein", 2999, 42, "#1 Bestseller", true, "flavor"),
                        new Product("pistachio", "Pistachio Cream", "20 scoops • 24g protein", 2999, 28, "Staff Pick", true, "flavor"),
                        new Product("berry", "Wild Berry", "20 scoops • 24g protein", 2999, 19, "Limited Drop", true, "flavor"),
                        new Product("chai", "Chai Spice", "20 scoops • 24g protein", 2999, 34, "Morning Vibe", true, "flavor"),
                        new Product("matcha", "Matcha Oat", "20 scoops • 24g protein", 3199, 26, "New Drop", true, "flavor"),
                        new Product("mocha", "Cold Brew Mocha", "20 scoops • 25g protein", 3199, 31, "25g Protein", true, "flavor"),
                        new Product("bar-peanut", "Peanut Crunch Bar", "12 bars • 22g protein each", 1499, 50, "Bar Bestseller", true, "flavor"),
                        new Product("bar-cookie", "Cookie Crunch Bar", "12 bars • 20g protein each", 1599, 36, "Fan Favorite", true, "flavor"),
                        new Product("bar-fudge", "Double Fudge Bar", "12 bars • 22g protein each", 1599, 29, "Zero Sugar", true, "flavor"),
                        new Product("bar-caramel", "Salted Caramel Bar", "12 bars • 20g protein each", 1599, 22, "New Drop", true, "flavor"),
                        new Product("bundle-3pack", "3-Flavor Drop Box", "60 scoops + free neon shaker", 7499, 15, "Starter Trio", true, "bundle")
                ));
            }
        };
    }
}
