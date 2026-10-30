package com.example.hotelreservation.config;

import com.example.hotelreservation.model.Role;
import com.example.hotelreservation.model.Room;
import com.example.hotelreservation.model.RoomType;
import com.example.hotelreservation.model.UserAccount;
import com.example.hotelreservation.repository.RoomRepository;
import com.example.hotelreservation.repository.UserAccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedData(RoomRepository rooms,
                               UserAccountRepository userAccounts,
                               PasswordEncoder passwordEncoder) {
        return args -> {
            // Seed 40 curated luxury hotel rooms and suites if empty
            if (rooms.count() == 0) {
                rooms.save(new Room(101, RoomType.SINGLE, new BigDecimal("1800.00"), 1, "Bespoke garden retreat featuring private courtyard view, Simmons plush mattress, ergonomic workspace, and rain shower."));
                rooms.save(new Room(102, RoomType.DOUBLE, new BigDecimal("2600.00"), 2, "Superior double room overlooking the serene inner courtyard with rainfall shower and smart bedside controls."));
                rooms.save(new Room(103, RoomType.DOUBLE, new BigDecimal("3200.00"), 2, "Heritage twin room featuring dual bespoke beds, artisanal teak wood detailing, and private sun patio."));
                rooms.save(new Room(104, RoomType.DOUBLE, new BigDecimal("3600.00"), 2, "Deluxe King Terrace Room with direct poolside access, Italian espresso bar, and marble double vanity."));
                rooms.save(new Room(105, RoomType.DOUBLE, new BigDecimal("3100.00"), 2, "Botanical studio room with ergonomic work desk, plush double bedding, and deep soaking tub."));
                rooms.save(new Room(106, RoomType.DOUBLE, new BigDecimal("3400.00"), 2, "Belmond luxury seaside casita nestled in peaceful coconut groves with handcrafted teak sun loungers."));
                rooms.save(new Room(107, RoomType.DOUBLE, new BigDecimal("2900.00"), 2, "Heritage twin room with dual custom beds, Sino-Portuguese architectural accents, and marble bath."));
                rooms.save(new Room(108, RoomType.DOUBLE, new BigDecimal("2700.00"), 2, "Beachfront queen room featuring wooden sun patio footsteps away from calm crystal turquoise waters."));
                rooms.save(new Room(109, RoomType.DOUBLE, new BigDecimal("2950.00"), 2, "Chic beach club double room with pool access, soundproof double-glazed patio doors, and designer minibar."));
                rooms.save(new Room(110, RoomType.DOUBLE, new BigDecimal("3300.00"), 2, "Artist-designed premier room inspired by modern expressionism with hardwood flooring and designer furnishings."));
                rooms.save(new Room(201, RoomType.DELUXE, new BigDecimal("3900.00"), 3, "Executive Skyline Deluxe offering floor-to-ceiling river panoramas, deep soaking tub, and velvet lounge area."));
                rooms.save(new Room(202, RoomType.DOUBLE, new BigDecimal("2800.00"), 2, "Premium King with Balcony featuring sunset ocean views, teak sun loungers, and acoustic soundproofing."));
                rooms.save(new Room(203, RoomType.DELUXE, new BigDecimal("4500.00"), 4, "Deluxe Family Studio Suite equipped with king bed, convertible daybed, kitchenette, and dual vanities."));
                rooms.save(new Room(204, RoomType.DELUXE, new BigDecimal("5200.00"), 2, "Serenity Wellness Spa Suite with in-room cedar sauna, freestanding whirlpool bath, and aromatherapy bar."));
                rooms.save(new Room(205, RoomType.DELUXE, new BigDecimal("4200.00"), 2, "Adults-only tranquil deluxe suite with panoramic ocean sunset views, acoustic insulation, and deep soaking tub."));
                rooms.save(new Room(206, RoomType.DELUXE, new BigDecimal("3800.00"), 3, "Contemporary executive deluxe suite with floor-to-ceiling windows, smart bedside controls, and rainfall en-suite."));
                rooms.save(new Room(207, RoomType.DELUXE, new BigDecimal("3700.00"), 2, "Coastal teak deluxe room offering panoramic views of Chalok Bay reefs with private teak sunset sun deck."));
                rooms.save(new Room(208, RoomType.DELUXE, new BigDecimal("4100.00"), 2, "Stylish twin deluxe featuring vibrant mid-century interiors, rain shower, and rooftop infinity pool privileges."));
                rooms.save(new Room(209, RoomType.DELUXE, new BigDecimal("4600.00"), 3, "Secluded seaside deluxe room with spacious private terrace surrounded by tropical flowering gardens."));
                rooms.save(new Room(210, RoomType.DELUXE, new BigDecimal("3950.00"), 2, "Tranquil riverside deluxe room surrounded by lush tropical fauna, teak wooden accents, and mountain vistas."));
                rooms.save(new Room(301, RoomType.SUITE, new BigDecimal("6500.00"), 4, "Haven Grand Master Suite featuring a formal salon, 6-seat dining table, butler pantry, and wrap-around terrace."));
                rooms.save(new Room(302, RoomType.SUITE, new BigDecimal("7200.00"), 4, "Ambassador Executive Corner Suite with 270-degree skyline views, private meeting salon, and walk-in dressing room."));
                rooms.save(new Room(303, RoomType.SUITE, new BigDecimal("8400.00"), 4, "Pimalai hillside ocean villa perched above lush rainforest canopy with private infinity pool and stone soaking bath."));
                rooms.save(new Room(304, RoomType.SUITE, new BigDecimal("7600.00"), 4, "French colonial grand suite featuring polished teakwood floors, private salon, and expansive sunset balcony."));
                rooms.save(new Room(305, RoomType.SUITE, new BigDecimal("6900.00"), 3, "Riverside grand suite with sweeping vistas of Chao Phraya river traffic, Kasara lounge privileges, and plush parlor."));
                rooms.save(new Room(306, RoomType.SUITE, new BigDecimal("8900.00"), 4, "Bespoke cove terrace suite with custom hand-carved stone bath, private plunge pool, and panoramic ocean deck."));
                rooms.save(new Room(307, RoomType.SUITE, new BigDecimal("6100.00"), 4, "Opulent beachfront suite with oversized balcony, king bedding with Egyptian cotton linens, and spa bathroom."));
                rooms.save(new Room(308, RoomType.SUITE, new BigDecimal("7500.00"), 4, "Standalone heritage villa crafted with golden teak, outdoor sunken terrazzo bath, and peaceful lotus gardens."));
                rooms.save(new Room(309, RoomType.SUITE, new BigDecimal("6800.00"), 3, "Adults-only wellness villa with expansive open-air bath pavilion, timber sun deck, and lush garden seclusion."));
                rooms.save(new Room(310, RoomType.SUITE, new BigDecimal("6200.00"), 4, "Urban modernist master suite featuring private heated whirlpool jacuzzi, custom mood lighting, and butler service."));
                rooms.save(new Room(401, RoomType.SUITE, new BigDecimal("12500.00"), 4, "Royal Penthouse Suite occupying the 4th floor with private heated rooftop plunge pool and fire pit lounge."));
                rooms.save(new Room(402, RoomType.SUITE, new BigDecimal("18000.00"), 5, "Presidential Residence with 2 master bedroom wings, dedicated 24/7 personal butler service, and private elevator."));
                rooms.save(new Room(403, RoomType.SUITE, new BigDecimal("11000.00"), 4, "Luxury two-bedroom pool villa with enclosed sun courtyard, ten-meter pool, and gourmet kitchen amenities."));
                rooms.save(new Room(404, RoomType.SUITE, new BigDecimal("9800.00"), 4, "Contemporary beachfront villa featuring private infinity edge plunge pool, sunken seating, and direct sand access."));
                rooms.save(new Room(405, RoomType.SUITE, new BigDecimal("10500.00"), 4, "Iconic Bill Bensley designed lagoon pool villa with sunken outdoor terrazzo tub, Thai silk textiles, and butler service."));
                rooms.save(new Room(406, RoomType.SUITE, new BigDecimal("9200.00"), 4, "Sprawling oceanfront teak villa overlooking coral islands with private horizon pool and limestone bathroom."));
                rooms.save(new Room(407, RoomType.SUITE, new BigDecimal("8800.00"), 4, "Traditional eco-luxury pool villa handcrafted with intricate Thai teak carvings, waterfall pool, and panoramic bay views."));
                rooms.save(new Room(408, RoomType.SUITE, new BigDecimal("8500.00"), 3, "Exclusive cliffside pool villa serviced with L'Occitane en Provence spa therapies, private infinity pool, and sunset deck."));
                rooms.save(new Room(409, RoomType.SUITE, new BigDecimal("9500.00"), 4, "Glamorous white penthouse overlooking Lipa Noi sunset beaches with circular spa bath and private DJ sound system."));
                rooms.save(new Room(410, RoomType.SUITE, new BigDecimal("7900.00"), 3, "Architectural treehouse villa nestled high in coastal rock canopy with private observation deck and sea breeze bath."));
            }

            // Seed demo development users safely if not present
            seedUserIfNotExists(
                    userAccounts,
                    passwordEncoder,
                    System.getenv().getOrDefault("DEMO_ADMIN_USERNAME", "demo-admin"),
                    "admin@havenhouse.com",
                    System.getenv().getOrDefault("DEMO_ADMIN_PASSWORD", "Admin@123"),
                    Role.ADMIN
            );

            seedUserIfNotExists(
                    userAccounts,
                    passwordEncoder,
                    System.getenv().getOrDefault("DEMO_MANAGER_USERNAME", "demo-manager"),
                    "manager@havenhouse.com",
                    System.getenv().getOrDefault("DEMO_MANAGER_PASSWORD", "Manager@123"),
                    Role.MANAGER
            );

            seedUserIfNotExists(
                    userAccounts,
                    passwordEncoder,
                    System.getenv().getOrDefault("DEMO_RECEPTIONIST_USERNAME", "demo-receptionist"),
                    "receptionist@havenhouse.com",
                    System.getenv().getOrDefault("DEMO_RECEPTIONIST_PASSWORD", "Recep@123"),
                    Role.RECEPTIONIST
            );

            seedUserIfNotExists(
                    userAccounts,
                    passwordEncoder,
                    System.getenv().getOrDefault("DEMO_CUSTOMER_USERNAME", "demo-customer"),
                    "customer@havenhouse.com",
                    System.getenv().getOrDefault("DEMO_CUSTOMER_PASSWORD", "Customer@123"),
                    Role.CUSTOMER
            );
        };
    }

    private void seedUserIfNotExists(UserAccountRepository repo,
                                     PasswordEncoder encoder,
                                     String username,
                                     String email,
                                     String rawPassword,
                                     Role role) {
        if (!repo.existsByUsernameIgnoreCase(username) && !repo.existsByEmailIgnoreCase(email)) {
            UserAccount account = new UserAccount(
                    username,
                    email,
                    encoder.encode(rawPassword),
                    role,
                    true
            );
            repo.save(account);
        }
    }
}
