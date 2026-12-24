package com.sundarbans;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

@Service
public class AnalysisService {

    private final ChangeResult result;
    private final PatchStats patchStats;
    private final LossBreakdown lossBreakdown;


    public AnalysisService() throws IOException {
        SatelliteImage img2019 = new SatelliteImage("data/sundarbans_2019.tif");
        SatelliteImage img2025 = new SatelliteImage("data/sundarbans_2025.tif");
        float[][] n2019 = NdviCalculator.calculate(img2019);
        float[][] n2025 = NdviCalculator.calculate(img2025);

        this.result = ChangeDetector.compare(n2019, n2025);

        boolean[][]   mask  = ChangeDetector.lossMask(n2019, n2025);
        List<Integer> sizes = PatchFinder.findPatchSizes(mask);
        this.patchStats = new PatchStats(sizes.size(), Collections.max(sizes) * 0.01);

        this.lossBreakdown = ChangeDetector.classifyLoss(n2019, n2025);
    }

    public ChangeResult getResult()           { return result; }
    public PatchStats getPatchStats()         { return patchStats; }
    public LossBreakdown getLossBreakdown()   { return lossBreakdown; }
}