package com.attraction.config;

import com.attraction.entity.*;
import com.attraction.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final FanAccountRepository fanAccountRepository;
    private final ConcertRepository concertRepository;
    private final TicketCategoryRepository ticketCategoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (fanAccountRepository.count() == 0) {
            initializeData();
        }
    }

    private void initializeData() {
        FanAccount fan = new FanAccount();
        fan.setEmail("fan@example.com");
        fan.setPassword(passwordEncoder.encode("password"));
        fan.setFullName("John Doe");
        fan.setRole(FanAccount.Role.FAN);
        fanAccountRepository.save(fan);

        FanAccount admin = new FanAccount();
        admin.setEmail("admin@example.com");
        admin.setPassword(passwordEncoder.encode("admin"));
        admin.setFullName("Admin User");
        admin.setRole(FanAccount.Role.ADMIN);
        fanAccountRepository.save(admin);

        Concert concert1 = new Concert();
        concert1.setName("Summer Music Festival 2024");
        concert1.setShowDate(LocalDate.of(2024, 7, 15));
        concert1.setLocation("National Stadium");
        concertRepository.save(concert1);

        Concert concert2 = new Concert();
        concert2.setName("Rock Night Live");
        concert2.setShowDate(LocalDate.of(2024, 8, 20));
        concert2.setLocation("City Arena");
        concertRepository.save(concert2);

        TicketCategory vvip1 = new TicketCategory();
        vvip1.setConcertId(concert1.getId());
        vvip1.setName("VVIP");
        vvip1.setPrice(new BigDecimal("5000000"));
        vvip1.setRemainingQuantity(50);
        ticketCategoryRepository.save(vvip1);

        TicketCategory vip1 = new TicketCategory();
        vip1.setConcertId(concert1.getId());
        vip1.setName("VIP");
        vip1.setPrice(new BigDecimal("3000000"));
        vip1.setRemainingQuantity(100);
        ticketCategoryRepository.save(vip1);

        TicketCategory ga1 = new TicketCategory();
        ga1.setConcertId(concert1.getId());
        ga1.setName("GA");
        ga1.setPrice(new BigDecimal("1000000"));
        ga1.setRemainingQuantity(500);
        ticketCategoryRepository.save(ga1);

        TicketCategory vvip2 = new TicketCategory();
        vvip2.setConcertId(concert2.getId());
        vvip2.setName("VVIP");
        vvip2.setPrice(new BigDecimal("4500000"));
        vvip2.setRemainingQuantity(30);
        ticketCategoryRepository.save(vvip2);

        TicketCategory vip2 = new TicketCategory();
        vip2.setConcertId(concert2.getId());
        vip2.setName("VIP");
        vip2.setPrice(new BigDecimal("2500000"));
        vip2.setRemainingQuantity(80);
        ticketCategoryRepository.save(vip2);

        TicketCategory ga2 = new TicketCategory();
        ga2.setConcertId(concert2.getId());
        ga2.setName("GA");
        ga2.setPrice(new BigDecimal("800000"));
        ga2.setRemainingQuantity(400);
        ticketCategoryRepository.save(ga2);

        System.out.println("Sample data initialized successfully!");
        System.out.println("Test accounts:");
        System.out.println("  Fan: fan@example.com / password");
        System.out.println("  Admin: admin@example.com / admin");
    }
}
