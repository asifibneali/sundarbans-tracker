package com.sundarbans;

import ch.qos.logback.core.pattern.color.BlueCompositeConverter;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.image.Raster;
import java.io.File;
import java.io.IOException;

public class SatelliteImage {

    // Band numbers, named so nobody has to remember "2 = red"
    public static final int RED = 2;
    public static final int NIR = 3;
    public static final int BLUE = 0;
    public static final int GREEN = 1;

    private final Raster raster;   // the pixel grid, hidden inside the class

    // Constructor: loads the file when the object is created
    public SatelliteImage(String path) throws IOException {
        this.raster = ImageIO.read(new File(path)).getRaster();
    }

    public int getWidth() {
        return raster.getWidth();
    }

    public int getHeight() {
        return raster.getHeight();
    }

    public int getRed(int x, int y) {
        return raster.getSample(x, y, RED);
    }

    public int getNir(int x, int y) {
        return raster.getSample(x, y, NIR);
    }
    public void saveTrueColour(String path) throws IOException{
        int width = getWidth();
        int height = getHeight();
        BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for(int y = 0; y<height; y++){
            for(int x = 0; x<width; x++){
                int red = raster.getSample(x, y, RED);
                int green = raster.getSample(x,y, GREEN);
                int blue = raster.getSample(x,y, BLUE);
                if(red == 0 && green == 0 && blue == 0){
                    img.setRGB(x, y, 0x00000000);
                }
                else{
                    int r = Math.min(255, red   * 255 / 1500);
                    int g = Math.min(255, green * 255 / 1500);
                    int b = Math.min(255, blue  * 255 / 1500);
                    int argb = (255 << 24) | (r << 16) | (g << 8) | b;
                    img.setRGB(x, y, argb);
                }
            }
        }
        ImageIO.write(img, "png", new File(path));
    }
}