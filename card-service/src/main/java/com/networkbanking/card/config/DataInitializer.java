package com.networkbanking.card.config;

import com.networkbanking.card.entity.Card;
import com.networkbanking.card.repository.CardRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initCards(CardRepository cardRepository) {
        return args -> {
            if (cardRepository.count() > 0) return;

            Card credit = new Card();
            credit.setUserId(1L);
            credit.setCardType("CREDIT");
            credit.setCardNumber("4532-****-****-7891");
            credit.setCardHolderName("Demo User");
            credit.setExpiryDate(LocalDate.of(2028, 12, 31));
            credit.setCreditLimit(new BigDecimal("200000"));
            credit.setAvailableLimit(new BigDecimal("165000"));
            cardRepository.save(credit);

            Card debit = new Card();
            debit.setUserId(1L);
            debit.setCardType("DEBIT");
            debit.setCardNumber("5412-****-****-3456");
            debit.setCardHolderName("Demo User");
            debit.setExpiryDate(LocalDate.of(2027, 6, 30));
            debit.setCreditLimit(new BigDecimal("100000"));
            debit.setAvailableLimit(new BigDecimal("85000"));
            cardRepository.save(debit);
        };
    }
}
