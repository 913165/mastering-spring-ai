package com.floorbank.support.vision;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.util.MimeTypeUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ChequeReaderController {

    private static final Set<String> CHEQUES = Set.of("cheque-anjali", "cheque-george");

    private final ChatClient chatClient;

    public ChequeReaderController(OpenAiChatModel chatModel) {
        this.chatClient = ChatClient.create(chatModel);
    }

    @GetMapping("/vision/cheque")
    public ChequeCheck read(@RequestParam String photo) {
        if (!CHEQUES.contains(photo)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unknown cheque");
        }

        ChequeDetails details = chatClient.prompt()
                .user(u -> u.text("""
                                Read this cheque. amountInFigures is the number in the box with the rupee sign.
                                amountInWords is the amount written in words, as a number.
                                dateDigits are the eight digits in the date boxes, copied exactly as written.
                                Use null for anything you cannot read.""")
                        .media(MimeTypeUtils.IMAGE_JPEG, new ClassPathResource("static/photos/" + photo + ".jpg")))
                .call()
                .entity(ChequeDetails.class);

        List<String> problems = check(details);
        return new ChequeCheck(photo, details, problems, problems.isEmpty());
    }

    private List<String> check(ChequeDetails cheque) {
        List<String> problems = new ArrayList<>();
        if (!cheque.signed()) {
            problems.add("The cheque is not signed");
        }
        if (cheque.amountInFigures() == null || cheque.amountInWords() == null
                || cheque.amountInFigures().compareTo(cheque.amountInWords()) != 0) {
            problems.add("The amount in words does not match the amount in figures");
        }
        LocalDate date = parseDate(cheque.dateDigits());
        LocalDate today = LocalDate.now();
        if (date == null) {
            problems.add("The date could not be read");
        } else if (date.isBefore(today.minusMonths(3))) {
            problems.add("The cheque is more than three months old");
        } else if (date.isAfter(today)) {
            problems.add("The cheque is post-dated");
        }
        return problems;
    }

    private LocalDate parseDate(String digits) {
        try {
            return LocalDate.parse(digits, DateTimeFormatter.ofPattern("ddMMyyyy"));
        } catch (DateTimeParseException | NullPointerException e) {
            return null;
        }
    }

    public record ChequeDetails(String payee, BigDecimal amountInFigures, BigDecimal amountInWords,
                                String dateDigits, String chequeNumber, boolean signed) {
    }

    public record ChequeCheck(String photo, ChequeDetails cheque, List<String> problems, boolean accepted) {
    }
}
