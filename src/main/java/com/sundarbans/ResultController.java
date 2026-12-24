package com.sundarbans;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Collections;
import java.util.List;

import java.io.IOException;

@RestController
public class ResultController {

    @GetMapping("/api/result")
    public ChangeResult result() throws IOException {
        SatelliteImage img2019 = new SatelliteImage("data/sundarbans_2019.tif");
        SatelliteImage img2025 = new SatelliteImage("data/sundarbans_2025.tif");
        float[][] n2019 = NdviCalculator.calculate(img2019);
        float[][] n2025 = NdviCalculator.calculate(img2025);
        return ChangeDetector.compare(n2019, n2025);

    }
    @GetMapping("/api/patches")
    public PatchStats patches() throws IOException {
        SatelliteImage img2019 = new SatelliteImage("data/sundarbans_2019.tif");
        SatelliteImage img2025 = new SatelliteImage("data/sundarbans_2025.tif");
        float[][] n2019 = NdviCalculator.calculate(img2019);
        float[][] n2025 = NdviCalculator.calculate(img2025);
        boolean[][] mask = ChangeDetector.lossMask(n2019, n2025);
        List<Integer> sizes = PatchFinder.findPatchSizes(mask);
        int count = sizes.size();
        double largestHa = Collections.max(sizes) * 0.01;
        return new PatchStats(count, largestHa);
    }

    @GetMapping("/api/loss-breakdown")
    public LossBreakdown lossBreakdown() throws IOException {
        SatelliteImage img2019 = new SatelliteImage("data/sundarbans_2019.tif");
        SatelliteImage img2025 = new SatelliteImage("data/sundarbans_2025.tif");
        float[][] n2019 = NdviCalculator.calculate(img2019);
        float[][] n2025 = NdviCalculator.calculate(img2025);
        return ChangeDetector.classifyLoss(n2019, n2025);
    }
}