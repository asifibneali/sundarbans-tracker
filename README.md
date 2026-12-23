# Sundarbans Mangrove Change Tracker

A Java web app that measures mangrove forest change in the Sundarbans, Bangladesh, using free Sentinel-2 satellite imagery, and shows the results on an interactive map.

![Web dashboard: results panel and change map over satellite imagery](docs/dashboard.png)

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
5. **Web dashboard:** a Spring Boot server exposes the results through a REST API. A Leaflet map shows the 2019 and 2025 Sentinel-2 images with a before/after slider, and can overlay the change map at its real-world location.

## API

| Endpoint | Returns |
|---|---|
| `GET /api/result` | Forest before/after, loss and gain in hectares |
| `GET /api/patches` | Number of loss patches and size of the largest |

## Project structure

| Class | Responsibility |
|---|---|
| `SatelliteImage` | Loads a GeoTIFF and gives access to its red and near-infrared bands |
| `NdviCalculator` | Converts an image into a grid of NDVI values |
| `ChangeDetector` | Compares two years: counts change, builds the loss mask, draws the change map |
| `PatchFinder` | Finds connected loss patches using BFS |
| `ChangeResult`, `PatchStats` | Records holding the results, returned as JSON by the API |
| `ResultController` | REST endpoints for the web dashboard |
| `SundarbansApplication` | Starts the Spring Boot web server |
| `Main` | Runs the analysis in the console and saves the change map |

## Tech

Java 25 · Spring Boot · Maven · Leaflet · TwelveMonkeys ImageIO (BigTIFF support) · Google Earth Engine (data export) · Sentinel-2 L2A imagery (Copernicus)

## Running it

1. Export the two images from Google Earth Engine as `data/sundarbans_2019.tif` and `data/sundarbans_2025.tif` (bands B2, B3, B4, B8; 10 m; EPSG:32645). The data files are not included in this repository.
2. Open the project in IntelliJ IDEA and run `Main` to print the results and generate the change map.
3. Run `SundarbansApplication` and open http://localhost:8080 for the web dashboard.

## Limitations

- Thresholds (0.5 / 0.3) are fixed rules, not calibrated against field data.
- Tides change how much water sits under the mangrove canopy, which can affect NDVI.
- The analysis covers one ~10 × 11 km area and two dates.
- The change map is on a UTM grid while the web map uses latitude/longitude, so the overlay can be offset by up to ~75 m at its edges.

## Next steps

- Put the web app online so it can be used without installing anything
- Separate riverbank erosion from human clearing
- Automatic image download for any date range and area

---

*Built as a learning project, with the help of Claude (AI).*