package com.sundarbans;

import javax.imageio.ImageIO;
import java.awt.image.Raster;
import java.io.File;
import java.io.IOException;

public class SatelliteImage {

    // Band numbers, named so nobody has to remember "2 = red"
    public static final int RED = 2;
    public static final int NIR = 3;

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
}