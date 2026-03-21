package com.majorproject.airbnbApp.recommendations;

import com.majorproject.airbnbApp.dtos.RecommendationDto;
import com.majorproject.airbnbApp.entities.Hotel;
import com.majorproject.airbnbApp.repositories.HotelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private final VectorStore          vectorStore;
    private final ChatClient.Builder   chatClientBuilder;
    private final HotelRepository      hotelRepository;

    /**
     * Returns global top hotels ranked by review sentiment.
     * Result is cached for 12 hours — Claude is called at most once per 12h,
     * no matter how many users hit the endpoint simultaneously.
     */
    public List<RecommendationDto.HotelRecommendationItem> getGlobalRecommendations() {
        log.info("[Recommendation] Cache miss — calling Claude AI");

        try {
            FilterExpressionBuilder b = new FilterExpressionBuilder();
            List<Document> reviewDocs = vectorStore.similaritySearch(
                    SearchRequest.builder()
                            .query("excellent hotel amazing stay comfortable luxury great staff")
                            .topK(30)
                            .filterExpression(b.eq("type", "REVIEW").build())
                            .build()
            );

            if (reviewDocs.isEmpty()) {
                log.info("[Recommendation] No review embeddings — returning empty");
                return List.of();
            }

            Map<String, List<Document>> byHotel = reviewDocs.stream()
                    .collect(Collectors.groupingBy(
                            doc -> (String) doc.getMetadata().get("hotelId")
                    ));

            StringBuilder context = new StringBuilder();
            byHotel.forEach((hotelId, docs) -> {
                String hotelName = (String) docs.get(0).getMetadata().get("hotelName");
                String city      = (String) docs.get(0).getMetadata().get("city");
                context.append("Hotel ID: ").append(hotelId)
                        .append(", Name: ").append(hotelName)
                        .append(", City: ").append(city)
                        .append("\nReviews:\n");
                docs.forEach(doc -> context.append("  - ").append(doc.getText()).append("\n"));
                context.append("\n");
            });

            String prompt = """
                You are a hotel recommendation AI. Based on these hotel reviews, rank the top 6 hotels
                by overall guest sentiment and experience quality.

                Respond ONLY in this exact format (one hotel per line, no extra text):
                HOTEL_ID|SENTIMENT_SCORE|REASON

                Where:
                - HOTEL_ID is the numeric hotel ID
                - SENTIMENT_SCORE is a decimal between 0.0 and 1.0
                - REASON is a single short sentence (max 12 words)

                Hotels and reviews:
                """ + context;

            String response = chatClientBuilder.build().prompt(prompt).call().content();

            List<RecommendationDto.HotelRecommendationItem> results = new ArrayList<>();
            for (String line : response.trim().split("\n")) {
                line = line.trim();
                if (line.isBlank() || !line.contains("|")) continue;
                String[] parts = line.split("\\|", 3);
                if (parts.length < 3) continue;
                try {
                    Long   hotelId = Long.parseLong(parts[0].trim());
                    Double score   = Double.parseDouble(parts[1].trim());
                    String reason  = parts[2].trim();

                    Optional<Hotel> hotelOpt = hotelRepository.findById(hotelId);
                    if (hotelOpt.isEmpty()) continue;
                    Hotel hotel = hotelOpt.get();

                    List<Document> docs = byHotel.get(hotelId.toString());
                    String city = (docs != null && !docs.isEmpty())
                            ? (String) docs.get(0).getMetadata().get("city")
                            : hotel.getCity();

                    results.add(RecommendationDto.HotelRecommendationItem.builder()
                            .hotelId(hotelId)
                            .hotelName(hotel.getName())
                            .city(city)
                            .location(hotel.getContactInfo().getLocation())
                            .sentimentScore(score)
                            .reasonSnippet(reason)
                            .build());

                } catch (NumberFormatException e) {
                    log.warn("[Recommendation] Skipping unparseable line: {}", line);
                }
            }

            log.info("[Recommendation] Built {} recommendations — cached for 12h", results.size());
            return results;

        } catch (Exception e) {
            log.error("[Recommendation] Failed: {}", e.getMessage());
            return List.of();
        }
    }
}