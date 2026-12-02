package com.laptopshop.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.laptopshop.dto.AiChatRequest;
import com.laptopshop.dto.AiChatResponse;
import com.laptopshop.dto.AiProductSuggestion;
import com.laptopshop.entity.Product;
import com.laptopshop.repository.ProductRepository;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.springframework.http.HttpStatus.BAD_REQUEST;

@Service
@RequiredArgsConstructor
@Slf4j
public class AiChatService {

    private static final int DEFAULT_LIMIT = 5;
    private static final int MAX_LIMIT = 10;
    private static final DateTimeFormatter DEBUG_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ProductRepository productRepository;
    private final WebClient.Builder webClientBuilder;

    @Value("${app.ai.gemini.key:}")
    private String geminiKey;

    @Value("${app.ai.gemini.model:gemini-1.5-flash}")
    private String geminiModel;

    @Value("${app.ai.debug-file:logs/ai-chat-debug.log}")
    private String aiDebugFile;

    @Transactional(readOnly = true)
    public AiChatResponse chat(AiChatRequest request) {
        if (request == null || !StringUtils.hasText(request.getMessage())) {
            throw new ResponseStatusException(BAD_REQUEST, "Message is required");
        }
        if (!StringUtils.hasText(geminiKey)) {
            throw new ResponseStatusException(BAD_REQUEST, "GEMINI_KEY is not configured");
        }

        int limit = resolveLimit(request.getLimit());
        List<Product> products = productRepository.findAll(
                PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "id"))
        ).getContent();
        List<AiProductSuggestion> suggestions = toSuggestions(products);
        String prompt = buildPrompt(request.getMessage().trim(), suggestions);
        writeAiDebugFile(request.getMessage().trim(), products, suggestions, prompt);

        GeminiResponse response = webClientBuilder.build()
                .post()
                .uri("https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={key}",
                        geminiModel, geminiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(Map.of(
                        "contents", List.of(
                                Map.of(
                                        "role", "user",
                                        "parts", List.of(Map.of("text", prompt))
                                )
                        )
                ))
                .retrieve()
                .bodyToMono(GeminiResponse.class)
                .block(Duration.ofSeconds(20));

        String reply = response != null ? response.firstText() : "";
        return AiChatResponse.builder()
                .reply(reply != null ? reply : "")
                .suggestions(suggestions)
                .build();
    }

    private int resolveLimit(Integer requested) {
        if (requested == null || requested <= 0) {
            return DEFAULT_LIMIT;
        }
        return Math.min(requested, MAX_LIMIT);
    }

    private List<AiProductSuggestion> toSuggestions(List<Product> products) {
        List<AiProductSuggestion> results = new ArrayList<>();
        for (Product product : products) {
            String brandName = product.getBrand() != null ? product.getBrand().getName() : null;
            String categoryName = product.getCategory() != null ? product.getCategory().getName() : null;
            results.add(AiProductSuggestion.builder()
                    .id(product.getId())
                    .name(product.getName())
                    .brandName(brandName)
                    .categoryName(categoryName)
                    .build());
        }
        return results;
    }

    private void writeAiDebugFile(
            String message,
            List<Product> products,
            List<AiProductSuggestion> suggestions,
            String prompt
    ) {
        Path debugPath = Path.of(aiDebugFile);
        try {
            Path parent = debugPath.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }

            Files.writeString(
                    debugPath,
                    buildAiDebugContent(message, products, suggestions, prompt),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
            log.info("AI chat debug written to {}", debugPath.toAbsolutePath());
        } catch (IOException ex) {
            log.warn("Cannot write AI chat debug file: {}", debugPath.toAbsolutePath(), ex);
        }
    }

    private String buildAiDebugContent(
            String message,
            List<Product> products,
            List<AiProductSuggestion> suggestions,
            String prompt
    ) {
        String lineSeparator = System.lineSeparator();
        StringBuilder builder = new StringBuilder();

        builder.append(lineSeparator)
                .append("============================================================").append(lineSeparator)
                .append("AI CHAT DEBUG - ").append(LocalDateTime.now().format(DEBUG_TIME_FORMATTER)).append(lineSeparator)
                .append("============================================================").append(lineSeparator)
                .append("USER MESSAGE:").append(lineSeparator)
                .append(message).append(lineSeparator).append(lineSeparator)
                .append("PRODUCTS (").append(products.size()).append("):").append(lineSeparator);

        for (Product product : products) {
            appendProductDebugLine(builder, product, lineSeparator);
        }

        builder.append(lineSeparator)
                .append("SUGGESTIONS (").append(suggestions.size()).append("):").append(lineSeparator);

        for (AiProductSuggestion item : suggestions) {
            builder.append("- id: ").append(item.getId())
                    .append(", name: ").append(item.getName())
                    .append(", brand: ").append(StringUtils.hasText(item.getBrandName()) ? item.getBrandName() : "---")
                    .append(", category: ").append(StringUtils.hasText(item.getCategoryName()) ? item.getCategoryName() : "---")
                    .append(lineSeparator);
        }

        builder.append(lineSeparator)
                .append("PROMPT:").append(lineSeparator)
                .append(prompt).append(lineSeparator)
                .append("============================================================").append(lineSeparator);

        return builder.toString();
    }

    private void appendProductDebugLine(StringBuilder builder, Product product, String lineSeparator) {
        String brandName = product.getBrand() != null ? product.getBrand().getName() : "---";
        String categoryName = product.getCategory() != null ? product.getCategory().getName() : "---";

        builder.append("- id: ").append(product.getId())
                .append(", name: ").append(product.getName())
                .append(", brand: ").append(brandName)
                .append(", category: ").append(categoryName)
                .append(", enabled: ").append(product.isEnabled())
                .append(lineSeparator);

        if (product.getVariants() == null || product.getVariants().isEmpty()) {
            return;
        }

        product.getVariants().forEach(variant ->
                builder.append("  + variantId: ").append(variant.getId())
                        .append(", sku: ").append(variant.getSku())
                        .append(", price: ").append(variant.getPrice())
                        .append(", color: ").append(StringUtils.hasText(variant.getColor()) ? variant.getColor() : "---")
                        .append(lineSeparator)
        );
    }

    private String buildPrompt(String message, List<AiProductSuggestion> suggestions) {
        StringBuilder builder = new StringBuilder();
        builder.append("You are a laptop shop assistant. Answer in Vietnamese.\n");
        builder.append("Suggest suitable products from the list when relevant.\n\n");
        builder.append("Available products:\n");
        for (AiProductSuggestion item : suggestions) {
            builder.append("- id: ").append(item.getId())
                    .append(", name: ").append(item.getName());
            if (StringUtils.hasText(item.getBrandName())) {
                builder.append(", brand: ").append(item.getBrandName());
            }
            if (StringUtils.hasText(item.getCategoryName())) {
                builder.append(", category: ").append(item.getCategoryName());
            }
            builder.append("\n");
        }
        builder.append("\nUser question: ").append(message).append("\n");
        builder.append("Provide a concise helpful answer and include product ids if you recommend any.");
        return builder.toString();
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class GeminiResponse {
        private List<Candidate> candidates;

        String firstText() {
            if (candidates == null || candidates.isEmpty()) {
                return "";
            }
            Candidate candidate = candidates.get(0);
            if (candidate == null || candidate.content == null || candidate.content.parts == null) {
                return "";
            }
            for (Part part : candidate.content.parts) {
                if (part != null && StringUtils.hasText(part.text)) {
                    return part.text;
                }
            }
            return "";
        }
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Candidate {
        private Content content;
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Content {
        private List<Part> parts;
    }

    @Getter
    @Setter
    @JsonIgnoreProperties(ignoreUnknown = true)
    private static class Part {
        private String text;
    }
}
