package com.sundarbans;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ResultController {

    private final AnalysisService analysis;

    // Spring passes in the AnalysisService it created at startup
    public ResultController(AnalysisService analysis) {
        this.analysis = analysis;
    }

    @GetMapping("/api/result")
    public ChangeResult result() {
        return analysis.getResult();
    }

    @GetMapping("/api/patches")
    public PatchStats patches() {
        return analysis.getPatchStats();
    }

    @GetMapping("/api/loss-breakdown")
    public LossBreakdown lossBreakdown() {
        return analysis.getLossBreakdown();
    }
}