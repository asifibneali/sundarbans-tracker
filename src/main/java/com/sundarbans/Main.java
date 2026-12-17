package com.sundarbans;

import javax.imageio.ImageIO;
import java.awt.image.Raster;
import java.io.File;
import java.io.IOException;
import java.awt.image.BufferedImage;

public class Main {

    // Reads a GeoTIFF and returns its pixel grid (4 bands: blue, green, red, NIR)
    static Raster readBands(String path) throws IOException {
        return ImageIO.read(new File(path)).getRaster();
    }
    static float[][] ndvi(Raster r) {
        // 1. create a float[height][width] array
        int height = r.getHeight();
        int width = r.getWidth();
        float[][] result = new float[height][width];
        // 2. loop over every row y and column x
        for(int y = 0; y< height; y++){
            for(int x = 0; x< width ;x++){
                // 3. get red (band 2) and nir (band 3) as doubles
                float red = r.getSample(x, y, 2);
                float nir = r.getSample(x, y, 3);
                // 4. if red + nir == 0, store Float.NaN (no-data corner)
                if(red + nir == 0){
                    result[y][x] = Float.NaN;
                }
                //    otherwise store (nir - red) / (nir + red)
                else {
                    result[y][x] = (nir - red)/ (nir + red);
                }
            }
        }



        // 5. return the array
        return result;
    }

    public static void main(String[] args) throws IOException {
        SatelliteImage test = new SatelliteImage("data/sundarbans_2019.tif");
        System.out.println("Class test: " + test.getWidth() + " x " + test.getHeight()
                + ", red = " + test.getRed(500, 500) + ", NIR = " + test.getNir(500, 500));

        Raster r2019 = readBands("data/sundarbans_2019.tif");

        System.out.println("Width:  " + r2019.getWidth());
        System.out.println("Height: " + r2019.getHeight());
        System.out.println("Bands:  " + r2019.getNumBands());

        int nir = r2019.getSample(500, 500, 3);   // band 3 = near-infrared (B8)
        int red = r2019.getSample(500, 500, 2);   // band 2 = red (B4)
        System.out.println("Pixel (500,500): red = " + red + ", NIR = " + nir);
        float[][] n2019 = ndvi(r2019);
        System.out.println("NDVI at (500,500): " + n2019[500][500]);
        Raster r2025 = readBands("data/sundarbans_2025.tif");
        float[][] n2025 = ndvi(r2025);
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

