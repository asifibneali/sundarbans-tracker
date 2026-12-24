package com.sundarbans;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

public class Main {



    public static void main(String[] args) throws IOException {
        SatelliteImage img2019 = new SatelliteImage("data/sundarbans_2019.tif");
        float[][] n2019 = NdviCalculator.calculate(img2019);
        System.out.println("NDVI at (500,500): " + n2019[500][500]);

        SatelliteImage img2025 = new SatelliteImage("data/sundarbans_2025.tif");
        float[][] n2025 = NdviCalculator.calculate(img2025);

        ChangeResult result = ChangeDetector.compare(n2019, n2025);
        System.out.println(result);
        ChangeDetector.saveChangeMap(n2019, n2025, "src/main/resources/static/change_map.png");

        boolean[][] mask = ChangeDetector.lossMask(n2019, n2025);
        List<Integer> patches = PatchFinder.findPatchSizes(mask);
        System.out.println("Loss patches: " + patches.size());
        System.out.printf("Largest patch: %.2f ha%n", Collections.max(patches) * 0.01);
        img2019.saveTrueColour("src/main/resources/static/true_2019.png");
        img2025.saveTrueColour("src/main/resources/static/true_2025.png");
        LossBreakdown breakdown = ChangeDetector.classifyLoss(n2019, n2025);
        System.out.printf("Loss to water (erosion): %.2f ha%n", breakdown.toWaterHa());
        System.out.printf("Loss to land:            %.2f ha%n", breakdown.toLandHa());

    }


}

