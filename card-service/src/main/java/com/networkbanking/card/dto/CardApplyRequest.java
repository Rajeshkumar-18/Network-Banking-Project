package com.networkbanking.card.dto;

import java.math.BigDecimal;

public class CardApplyRequest {

    private Long userId;
    private String cardType;
    private String cardHolderName;
    private BigDecimal requestedCreditLimit;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getCardHolderName() {
        return cardHolderName;
    }

    public void setCardHolderName(String cardHolderName) {
        this.cardHolderName = cardHolderName;
    }

    public BigDecimal getRequestedCreditLimit() {
        return requestedCreditLimit;
    }

    public void setRequestedCreditLimit(BigDecimal requestedCreditLimit) {
        this.requestedCreditLimit = requestedCreditLimit;
    }
}
