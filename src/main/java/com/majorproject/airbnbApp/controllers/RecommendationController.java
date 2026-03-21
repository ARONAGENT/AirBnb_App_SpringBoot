package com.majorproject.airbnbApp.controllers;
import com.majorproject.airbnbApp.dtos.RecommendationDto;
import com.majorproject.airbnbApp.recommendations.RecommendationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/recommendations")
@RequiredArgsConstructor
@Slf4j
public class RecommendationController {

    private final RecommendationService recommendationService;

    @GetMapping
    public ResponseEntity<List<RecommendationDto.HotelRecommendationItem>> getRecommendations() {
        return ResponseEntity.ok(recommendationService.getGlobalRecommendations());
    }

}