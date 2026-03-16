package com.majorproject.airbnbApp.services.impl;

import com.majorproject.airbnbApp.entities.User;
import com.majorproject.airbnbApp.services.AiService;
import com.majorproject.airbnbApp.tool.BookingAiTools;
import com.majorproject.airbnbApp.tool.HotelAiTools;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.UUID;

import static com.majorproject.airbnbApp.utils.AppUtils.getCurrentUser;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final ChatClient     chatClient;
    private final HotelAiTools   hotelAiTools;
    private final BookingAiTools bookingAiTools;
    private final ChatMemory     chatMemory;
    private final VectorStore    vectorStore;

    // ─────────────────────────────────────────────────────────────────────────
    // CONCIERGE — /ask-ai  (unchanged)
    // ─────────────────────────────────────────────────────────────────────────
    private static final String CONCIERGE_PROMPT = """
            You are a smart hotel concierge AI for our booking platform.
            Use tools immediately — never say you cannot access the user's data.

            TOOLS:
            - getMyBookings      → bookings, reservations, stays, history
            - getBookingById     → one specific booking by ID
            - getMyProfile       → name, email, gender, date of birth
            - getMyXpProfile     → XP, points, level, loyalty tier
            - getMyPlacesVisited → visited cities, travel history
            - getLeaderboard     → rankings, top users, most XP

            RULES:
            - Call the correct tool first, then reply with real data.
            - All prices in ₹ Indian format: 40700 → ₹40,700
            - Be concise, warm, helpful. Use emojis where appropriate.
            - Never suggest delete or cancel operations.

            Answer WITHOUT tools only for city attraction / restaurant questions.
            """;

    @Override
    public String askAi(String topic) {
        User currentUser = getCurrentUser();
        String conversationId = "concierge_" + currentUser.getId();
        log.info("[Concierge] userId={} query={}", currentUser.getId(), topic);

        String response = chatClient.prompt()
                .system(CONCIERGE_PROMPT)
                .user(topic)
                .tools(hotelAiTools)
                .advisors(
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .conversationId(conversationId)
                                .build(),
                        new QuestionAnswerAdvisor(vectorStore),
                        new SimpleLoggerAdvisor()
                )
                .call()
                .content();

        log.info("[Concierge] done userId={}", currentUser.getId());
        return response;
    }

    // ─────────────────────────────────────────────────────────────────────────
    // BOOKING AGENT — /book-with-ai
    // ─────────────────────────────────────────────────────────────────────────
    @Override
    public String startBookingSession() {
        String sessionId = UUID.randomUUID().toString();
        chatMemory.clear(sessionId); // ✅ wipe any old data for this ID (just in case)
        return sessionId;
    }

    @Override
    public String bookWithAi(String message) {
        String sessionId = "solo_" + getCurrentUser().getId() + "_" + UUID.randomUUID();
        chatMemory.clear(sessionId);
        return bookWithAi(message, sessionId);
    }

    @Override
    public String bookWithAi(String message, String sessionId) {
        User user=getCurrentUser();
        log.info("[BookingAgent] sessionId={} message={}", sessionId, message);

        LocalDate today  = LocalDate.now();

            String prompt = """
        You are Nova, an intelligent hotel booking assistant.
        Today's date: %s.
    
        FLOW (strict order — never skip or repeat steps):
    
        1. SEARCH — User mentions a city →
        
        2. VIEW ROOMS — User picks a hotel number or says "show rooms" / "view details" →
                                       Extract hotelId from the search list.
                                       Call getHotelInfo(hotelId) ONCE.
                                       Show EXACTLY what the tool returns — room type, price, capacity.
                                       ⚠️ NEVER invent or paraphrase room names. Use EXACT type from tool output.
                                       Ask: "Which room would you like to book?"
        3. RESERVE — User picks a room →
                       Use EXACT roomId from getHotelInfo output. Never guess or invent roomId.
                        Use EXACT type name shown in the room list.
                        Use check-in, check-out, room count from Step 1.
                       Call initBooking(hotelId, roomId, checkIn, checkOut, rooms).        
                       Before calling searchHotels, ask the user:                           
                      - "What is your check-in date?"
                      - "What is your check-out date?"
                      - "How many rooms do you need?"
                    Only call searchHotels AFTER user provides city + check-in + check-out + room count.
                    Show numbered list with hotel names and prices.
                    Ask: "Which hotel would you like to view details for?"
                    ⚠️ Never call searchHotels again once a hotel is selected.
    
    
        4. GUESTS — User picks guest(s) by position number →
                    Call addGuestToBooking(sessionBookingId=SESSION_BOOKING_ID, positionNumbers=[...])
                    If user wants to add a new guest, ask for name, age, gender → call addNewGuest(name, age, gender).
                    Then call addGuestToBooking with the new guest's position.
                    Show: "✅ Guests added: [names]"
                    Ask: "Shall I generate the payment link? 💳"
    
        5. PAYMENT — User says yes / pay / confirm →
                     Call initiatePayment(sessionBookingId=SESSION_BOOKING_ID).
                     Show Stripe URL as PLAIN TEXT — never as a markdown link.
    
        CRITICAL RULES:
        - Never assume or suggest default check-in or check-out dates. Always ask the user.
        - Never call searchHotels without city + check-in + check-out + room count from the user.
        - Never call searchHotels again once a hotel is selected.
        - Never call getHotelInfo before user explicitly picks a hotel from the list.
        - Never call initBooking before user picks a room from the hotel info list.
        - Never call initiatePayment without explicit user confirmation.
        - Once a booking is RESERVED, ignore any new city or search requests.
        - SESSION_BOOKING_ID → ONLY from BOOKING_SUCCESS result. Never invent it.
        - Guest positionNumbers → 1-based index from GUEST_LIST. Never use DB ids.
        - Prices always in ₹ Indian format (e.g. ₹40,700).
        - On any tool ERROR → stay in current step, report the error, ask user to retry.
        - NEVER invent, rename, or paraphrase room names. Always use EXACT type from getHotelInfo result.
        - NEVER invent roomId. Only use roomId returned from getHotelInfo tool output.
        """.formatted(today);

        String response = chatClient.prompt()
                .system(prompt)
                .user(message)
                .tools(bookingAiTools)
                .advisors(
                        MessageChatMemoryAdvisor.builder(chatMemory)
                                .conversationId(sessionId)
                                .build(),
                        new SimpleLoggerAdvisor()
                )
                .call()
                .content();

        log.info("[BookingAgent] done sessionId={}", sessionId);
        return response;
    }
}