package com.networkbanking.card.controller;

import com.networkbanking.card.dto.CardApplyRequest;
import com.networkbanking.card.entity.Card;
import com.networkbanking.card.service.CardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Card>> getAllCards(@PathVariable Long userId) {
        return ResponseEntity.ok(cardService.getAllCards(userId));
    }

    @PostMapping("/apply")
    public ResponseEntity<Card> applyForCard(@RequestBody CardApplyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cardService.applyForCard(request));
    }

    @GetMapping("/user/{userId}/type/{cardType}")
    public ResponseEntity<List<Card>> getCardsByType(@PathVariable Long userId, @PathVariable String cardType) {
        return ResponseEntity.ok(cardService.getCardsByType(userId, cardType));
    }

    @GetMapping("/{cardId}")
    public ResponseEntity<Card> getCardDetails(@PathVariable Long cardId) {
        return ResponseEntity.ok(cardService.getCardById(cardId));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleError(IllegalArgumentException ex) {
        Map<String, String> error = new HashMap<String, String>();
        error.put("error", ex.getMessage());
        return ResponseEntity.badRequest().body(error);
    }
}
