package com.sundarbans;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

public class PatchFinder {

    public static List<Integer> findPatchSizes(boolean[][] mask) {
        int height = mask.length;
        int width = mask[0].length;
        boolean[][] visited = new boolean[height][width];
        List<Integer> sizes = new ArrayList<>();
        for(int y = 0; y<height; y++){
            for(int x = 0; x<width; x++){
                if(mask[y][x] && !visited[y][x]){
                    Queue<int[]> queue = new ArrayDeque<>();
                    queue.add(new int[]{y, x});
                    visited[y][x] = true;
                    int size = 0;
                    while(!queue.isEmpty()){
                        int[] cur = queue.poll();
                        size++;
                        for(int dy = -1; dy<= 1; dy++){
                            for(int dx = -1; dx <= 1;dx++){
                                if(dy == 0 && dx == 0){
                                    continue;
                                }
                                int ny = cur[0] + dy;               // neighbour's row
                                int nx = cur[1] + dx;               // neighbour's column

                                if (ny >= 0 && ny < height && nx >= 0 && nx < width
                                        && mask[ny][nx] && !visited[ny][nx]) {
                                    visited[ny][nx] = true;
                                    queue.add(new int[]{ny, nx});
                                }
                            }
                        }
                    }
                    sizes.add(size);
                }

            }
        }
        return sizes;
    }
}