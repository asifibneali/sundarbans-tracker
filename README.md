# Sundarbans Mangrove Change Tracker

A Java program that measures mangrove forest change in the Sundarbans, Bangladesh, using free Sentinel-2 satellite imagery.

![Change map: red = loss, yellow = gain, green = stable forest, blue = water](change_map.png)

## Results (study area: ~11,400 ha at the northern forest edge, dry season 2019 vs 2025)

| Measure | Value |
|---|---|
| Forest 2019 | 8,162 ha |
| Forest 2025 | 8,128 ha |
| Forest loss | 46.8 ha |
| Forest gain | 6.4 ha |
| Separate loss patches | 478 |
| Largest loss patch | 5.08 ha |

**Key finding:** most of the detected loss is not deforestation. The largest patches are thin strips along riverbanks, where the river eroded the shore and mangroves became water. A naive "vegetation dropped" rule would wrongly count this as clearing, so separating erosion from human-caused loss is an important next step.

## How it works

1. **Data:** cloud-free dry-season (Jan–Feb) composites of Sentinel-2 surface reflectance imagery, exported from Google Earth Engine as GeoTIFFs at 10 m resolution. Using the same season in both years avoids mistaking seasonal or monsoon effects for real change.
2. **Vegetation index:** for every pixel, the program calculates NDVI = (NIR − Red) / (NIR + Red). Chlorophyll absorbs red light while leaf structure reflects near-infrared, so dense forest scores high (~0.7–0.85) and water scores below zero.
3. **Change detection:** a pixel counts as **loss** if it was forest in 2019 (NDVI > 0.5) and is clearly not forest in 2025 (NDVI < 0.3). Each pixel covers 10 × 10 m = 0.01 ha.
4. **Patch detection:** touching loss pixels are grouped into patches using breadth-first search (BFS) with 8-way connectivity, to find how many separate areas were lost and how large each one is.

## Project structure

| Class | Responsibility |
|---|---|
| `SatelliteImage` | Loads a GeoTIFF and gives access to its red and near-infrared bands |
| `NdviCalculator` | Converts an image into a grid of NDVI values |
| `ChangeDetector` | Compares two years: counts change, builds the loss mask, draws the change map |
| `ChangeResult` | Record holding the results (forest before/after, loss, gain) |
| `PatchFinder` | Finds connected loss patches using BFS |
| `Main` | Runs the full analysis |

## Tech

Java 25 · Maven · TwelveMonkeys ImageIO (BigTIFF support) · Google Earth Engine (data export) · Sentinel-2 L2A imagery (Copernicus)

## Running it

1. Export the two images from Google Earth Engine as `data/sundarbans_2019.tif` and `data/sundarbans_2025.tif` (bands B2, B3, B4, B8; 10 m; EPSG:32645). The data files are not included in this repository.
2. Open the project in IntelliJ IDEA and run `Main`.
3. Results print to the console, and the map is saved as `change_map.png`.

## Limitations

- Thresholds (0.5 / 0.3) are fixed rules, not calibrated against field data.
- Tides change how much water sits under the mangrove canopy, which can affect NDVI.
- The analysis covers one ~10 × 11 km area and two dates.

## Next steps

- Separate riverbank erosion from human clearing
- A web dashboard (Spring Boot + interactive map with a before/after slider)
- Automatic image download for any date range and area

---

*Built as a learning project, with the help of Claude (AI)*