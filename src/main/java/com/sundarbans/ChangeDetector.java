package com.sundarbans;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ChangeDetector {
    static ChangeResult compare(float[][] before, float[][] after) {
        int forest2019 = 0;
        int forest2025 = 0;
        int loss = 0;
        int gain = 0;
        int height = before.length;
        int width = before[0].length;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {

                float a = before[y][x];
                float b = after[y][x];

                if ((Float.isNaN(a)) || Float.isNaN(b)) {
                    continue;
                }

                if (a > 0.5) {
                    forest2019++;
                }
                if (b > 0.5) {
                    forest2025++;
                }
                if (a > 0.5 && b < 0.3) {
                    loss++;
                }
                if (a < 0.3 && b > 0.5) {
                    gain++;
                }
            }
        }
        return new ChangeResult(forest2019 * 0.01, forest2025 * 0.01, loss * 0.01, gain * 0.01);
    }

    static void saveChangeMap(float[][] before, float[][] after, String path) throws IOException {
        int height = before.length;
        int width = before[0].length;

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float a = before[y][x];
                float b = after[y][x];
                if (Float.isNaN(a) || Float.isNaN(b)) {
                    img.setRGB(x, y, 0x00000000);
                } else if (a > 0.5 && b < 0.3) {
                    img.setRGB(x, y, 0xFFE0262F);
                } else if (a < 0.3 && b > 0.5) {
                    img.setRGB(x, y, 0xFFF2B51B);
                } else if (a > 0.5 && b > 0.5) {
                    img.setRGB(x, y, 0xFF2F6B3A);
                } else if (a < 0) {
                    img.setRGB(x, y, 0xFF7FA7C9);
                } else {
                    img.setRGB(x, y, 0xFFD9D4C7);
                }
            }
        }
        ImageIO.write(img, "png", new File(path));

    }

    public static boolean[][] lossMask(float[][] before, float[][] after) {
        int height = before.length;
        int width = before[0].length;

        boolean[][] mask = new boolean[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                float a = before[y][x];
                float b = after[y][x];

                if (a > 0.5 && b < 0.3) {
                    mask[y][x] = true;
                }
            }
        }
        return mask;
    }
    public static LossBreakdown classifyLoss(float[][] before, float[][] after){
        int height = before.length;
        int width = before[0].length;
        int toWater = 0;
        int toLand = 0;
        for(int y=0 ;y<height;y++){
            for(int x = 0; x<width;x++){
                float a = before[y][x];
                float b = after [y][x];
                if(a>0.5 && b<0.3){
                    if(b<0){
                        toWater++;
                    }
                    else{
                        toLand++;
                    }
                }
            }
        }
        return new LossBreakdown(toWater* 0.01, toLand*0.01);
    }
}