package com.majorproject.airbnbApp.services;

public interface AiService {

    /**
     * Ask the AI a question.
     * conversationId is resolved internally from SecurityContextHolder (current user's ID).
     *
     * @param topic The user's message / question
     */
    String askAi(String topic);

    /**
     * Call this ONCE when the booking page/tab opens.
     * Returns a fresh sessionId and clears old booking memory for this user.
     * Pass the returned sessionId as X-Session-Id on every /book-with-ai request.
     */
    String startBookingSession();

    String bookWithAi(String message);                        // fallback

    String bookWithAi(String message, String sessionId);      // isolated session


}
