package com.freegrow.playwrightpractice.controller;

import com.freegrow.playwrightpractice.entity.Batter;
import com.freegrow.playwrightpractice.entity.Pitcher;
import com.freegrow.playwrightpractice.service.CrawlingService;
import com.freegrow.playwrightpractice.service.PitcherCrawlingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crawling")
public class CrawlingController {

    private final CrawlingService crawlingService;
    private final PitcherCrawlingService pitcherCrawlingService;

    public CrawlingController(CrawlingService crawlingService, PitcherCrawlingService pitcherCrawlingService) {
        this.crawlingService = crawlingService;
        this.pitcherCrawlingService = pitcherCrawlingService;
    }

    @PostMapping("/batters/start")
    public ResponseEntity<List<Batter>> startBatterCrawling() {
        List<Batter> batters = crawlingService.startCrawling();
        return ResponseEntity.ok(batters);
    }

    @GetMapping("/batters")
    public ResponseEntity<List<Batter>> getAllBatters() {
        List<Batter> batters = crawlingService.getAllBatters();
        return ResponseEntity.ok(batters);
    }

    @PostMapping("/pitchers/start")
    public ResponseEntity<List<Pitcher>> startPitcherCrawling() {
        List<Pitcher> pitchers = pitcherCrawlingService.startCrawling();
        return ResponseEntity.ok(pitchers);
    }

    @GetMapping("/pitchers")
    public ResponseEntity<List<Pitcher>> getAllPitchers() {
        List<Pitcher> pitchers = pitcherCrawlingService.getAllPitchers();
        return ResponseEntity.ok(pitchers);
    }
}