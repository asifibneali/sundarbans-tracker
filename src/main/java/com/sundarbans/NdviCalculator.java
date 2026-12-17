package com.sundarbans;

public class NdviCalculator {

    public static float[][] calculate(SatelliteImage img) {
        int height = img.getHeight();
        int width = img.getWidth();
        float[][] result = new float[height][width];
        // 2. loop over every row y and column x
        for(int y = 0; y< height; y++){
            for(int x = 0; x< width ;x++){
                // 3. get red (band 2) and nir (band 3) as doubles
                float red = img.getRed(x, y);
                float nir = img.getNir(x, y);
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

        return result;
    }
}