package com.sundarbans;

import javax.imageio.ImageIO;
import java.awt.image.Raster;
import java.io.File;
import java.io.IOException;
import java.awt.image.BufferedImage;

public class Main {



    public static void main(String[] args) throws IOException {
        SatelliteImage img2019 = new SatelliteImage("data/sundarbans_2019.tif");
        float[][] n2019 = NdviCalculator.calculate(img2019);
        System.out.println("NDVI at (500,500): " + n2019[500][500]);

        SatelliteImage img2025 = new SatelliteImage("data/sundarbans_2025.tif");
        float[][] n2025 = NdviCalculator.calculate(img2025);

        compare(n2019, n2025);
        saveChangeMap(n2019, n2025, "change_map.png");
    }
    static void compare(float[][] before, float[][] after){
        int forest2019 = 0;
        int forest2025 = 0;
        int loss = 0;
        int gain = 0;
        int height = before.length;
        int width = before[0].length;
        for(int y = 0; y<height; y++){
            for(int x = 0; x<width; x++){

                float a = before[y][x];
                float b = after[y][x];

                if((Float.isNaN(a)) || Float.isNaN(b)){
                    continue;
                }

                if(a > 0.5){
                    forest2019++;
                }
                if(b > 0.5){
                    forest2025++;
                }
                if(a > 0.5 && b < 0.3){
                    loss++;
                }
                if(a < 0.3 && b > 0.5){
                    gain++;
                }
            }
        }
        System.out.printf("Forest 2019: %.0f ha%n", forest2019 * 0.01);
        System.out.printf("Forest 2025: %.0f ha%n", forest2025 * 0.01);
        System.out.printf("Loss: %.1f ha%n", loss * 0.01);
        System.out.printf("Gain: %.1f ha%n", gain * 0.01);
    }
    static void saveChangeMap(float[][] before, float[][] after, String path)throws IOException{
        int height = before.length;
        int width = before[0].length;

        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        for(int y = 0; y<height;y++){
            for(int x = 0; x<width; x++){
                float a = before[y][x];
                float b = after[y][x];
                if(Float.isNaN(a) || Float.isNaN(b)){
                    img.setRGB(x, y, 0x000000);
                }
                else if(a > 0.5 && b < 0.3){
                    img.setRGB(x, y,0xE0262F);
                }
                else if(a < 0.3 && b > 0.5){
                    img.setRGB(x, y, 0xF2B51B);
                }
                else if(a > 0.5 && b > 0.5){
                    img.setRGB(x, y, 0x2F6B3A);
                }
                else if(a < 0){
                    img.setRGB(x, y, 0x7FA7C9);
                }
                else{
                    img.setRGB(x, y, 	0xD9D4C7);
                }
            }
        }
        ImageIO.write(img, "png", new File(path));

    }


}

