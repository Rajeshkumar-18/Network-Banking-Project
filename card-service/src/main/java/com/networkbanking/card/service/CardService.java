package com.networkbanking.card.service;

import com.networkbanking.card.dto.CardApplyRequest;
import com.networkbanking.card.entity.Card;
import com.networkbanking.card.repository.CardRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class CardService {

    private static final Set<String> VALID_CARD_TYPES = new HashSet<String>(
            Arrays.asList("CREDIT", "DEBIT"));

    private final CardRepository cardRepository;

    public CardService(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    public List<Card> getAllCards(Long userId) {
        return cardRepository.findByUserId(userId);
    }

    public Card applyForCard(CardApplyRequest request) {
        if (request.getUserId() == null) {
            throw new IllegalArgumentException("User ID is required");
        }
        if (request.getCardType() == null || request.getCardType().trim().isEmpty()) {
            throw new IllegalArgumentException("Card type is required");
        }
        if (request.getCardHolderName() == null || request.getCardHolderName().trim().isEmpty()) {
            throw new IllegalArgumentException("Card holder name is required");
        }

        String cardType = request.getCardType().trim().toUpperCase();
        if (!VALID_CARD_TYPES.contains(cardType)) {
            throw new IllegalArgumentException("Invalid card type. Choose CREDIT or DEBIT");
        }

        BigDecimal creditLimit;
        if ("CREDIT".equals(cardType)) {
            if (request.getRequestedCreditLimit() == null
                    || request.getRequestedCreditLimit().compareTo(BigDecimal.valueOf(10000)) < 0) {
                throw new IllegalArgumentException("Credit limit must be at least 10,000");
            }
            creditLimit = request.getRequestedCreditLimit();
        } else {
            creditLimit = new BigDecimal("100000");
        }

        Card card = new Card();
        card.setUserId(request.getUserId());
        card.setCardType(cardType);
        card.setCardHolderName(request.getCardHolderName().trim());
        card.setCardNumber(generateCardNumber(cardType));
        card.setExpiryDate(LocalDate.now().plusYears(5));
        card.setCreditLimit(creditLimit);
        card.setAvailableLimit(creditLimit);
        card.setStatus("ACTIVE");
        return cardRepository.save(card);
    }

    private String generateCardNumber(String cardType) {
        int prefix = "CREDIT".equals(cardType) ? 4532 : 5412;
        int suffix = ThreadLocalRandom.current().nextInt(1000, 9999);
        return prefix + "-****-****-" + suffix;
    }

    public List<Card> getCardsByType(Long userId, String cardType) {
        return cardRepository.findByUserIdAndCardType(userId, cardType.toUpperCase());
    }

    public Card getCardById(Long cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new IllegalArgumentException("Card not found"));
    }
}
