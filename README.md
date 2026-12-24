# Sundarbans Mangrove Change Tracker

A Java web app that measures mangrove forest change in the Sundarbans, Bangladesh, using free Sentinel-2 satellite imagery, and shows the results on an interactive map with a before/after comparison.

**Live demo:** https://sundarbans-tracker.onrender.com *(free hosting: the first load after a quiet spell can take about a minute)*

![Web dashboard: results panel and before/after comparison over satellite imagery](docs/dashboard.png)

## Results

Study area: ~11,400 ha at the northern forest edge · dry season (Jan–Feb) 2019 vs 2025

| Measure | Value |
|---|---|
| Forest 2019 | 8,162 ha |
| Forest 2025 | 8,128 ha |
| Forest loss | 46.8 ha |
| ↳ Loss to water (erosion) | 21.1 ha |
| ↳ Loss to land | 25.7 ha |
| Forest gain | 6.4 ha |
| Separate loss patches | 478 |
| Largest loss patch | 5.08 ha |

**Key finding:** most of the detected loss is not deforestation. Splitting loss pixels by what they became in 2025 shows that 21.1 ha (45%) turned into water, meaning the river eroded the shore. Of the 25.7 ha that turned into land, about three quarters lies within 30 m of a river, most likely exposed mudbanks or tide differences along eroding shores. Only about a quarter sits near farmland at the forest edge, making it the main candidate for human clearing. Almost no loss was found deep inside the forest.

## How it works

1. **Data:** cloud-free dry-season (Jan–Feb) composites of Sentinel-2 surface reflectance imagery, exported from Google Earth Engine as GeoTIFFs at 10 m resolution. Using the same season in both years avoids mistaking seasonal or monsoon effects for real change.
2. **Vegetation index:** for every pixel, the program calculates NDVI = (NIR − Red) / (NIR + Red). Chlorophyll absorbs red light while leaf structure reflects near-infrared, so dense forest scores high (~0.7–0.85) and water scores below zero. Dividing by the total normalises for brightness, so scenes taken in different light conditions can be compared.
3. **Change detection:** a pixel counts as **loss** if it was forest in 2019 (NDVI > 0.5) and is clearly not forest in 2025 (NDVI < 0.3). Each pixel covers 10 × 10 m = 0.01 ha.
4. **Loss classification:** each loss pixel is labelled by what it became. NDVI below 0 in 2025 means it became **water** (erosion); 0 to 0.3 means it became **land** (bare ground, mud or crops).
5. **Patch detection:** touching loss pixels are grouped into patches using breadth-first search (BFS) with 8-way connectivity, to find how many separate areas were lost and how large each one is.
6. **Web dashboard:** a Spring Boot server runs the full analysis once at startup in a service class, and a REST controller serves the stored results as JSON. A Leaflet map shows the 2019 and 2025 Sentinel-2 images with a before/after slider, and can overlay the change map at its real-world location.

## Architecture

```
Browser (Leaflet map + stats panel)
        │  fetch JSON
        ▼
ResultController   ── REST endpoints
        │  asks for results
        ▼
AnalysisService    ── runs the analysis once at startup, keeps the results
        │  uses
        ▼
SatelliteImage · NdviCalculator · ChangeDetector · PatchFinder
```

## API

| Endpoint | Returns |
|---|---|
| `GET /api/result` | Forest before/after, loss and gain in hectares |
| `GET /api/patches` | Number of loss patches and size of the largest |
| `GET /api/loss-breakdown` | Loss split into "became water" and "became land" |

## Project structure

| Class | Responsibility |
|---|---|
| `SatelliteImage` | Loads a GeoTIFF, gives access to its bands, and saves a true-colour PNG |
| `NdviCalculator` | Converts an image into a grid of NDVI values |
| `ChangeDetector` | Compares two years: counts change, classifies loss, builds the loss mask, draws the change map |
| `PatchFinder` | Finds connected loss patches using BFS |
| `ChangeResult`, `PatchStats`, `LossBreakdown` | Records holding the results, returned as JSON by the API |
| `AnalysisService` | Runs the full analysis once at startup and keeps the results for the API |
| `ResultController` | REST endpoints for the web dashboard (receives `AnalysisService` via dependency injection) |
| `SundarbansApplication` | Starts the Spring Boot web server |
| `Main` | Runs the analysis in the console and generates the map images |

## Tech

Java 25 · Spring Boot · Maven · Leaflet · Docker · Render · TwelveMonkeys ImageIO (BigTIFF support) · Google Earth Engine (data export) · Sentinel-2 L2A imagery (Copernicus)

## Running it locally

1. Clone the repository and open it in IntelliJ IDEA. The two satellite images are included in `data/`.
2. Run `Main` to print the results and regenerate the change map and true-colour images used by the web page.
3. Run `SundarbansApplication` and open http://localhost:8080 for the web dashboard.

To use a different area or dates, export new images from Google Earth Engine (bands B2, B3, B4, B8; 10 m; EPSG:32645) as `data/sundarbans_2019.tif` and `data/sundarbans_2025.tif`.

## Deployment

The app is packaged with a two-stage `Dockerfile`: a Maven stage builds the JAR, and a slim Java 25 runtime stage runs it together with the data. It is hosted on Render's free tier, which redeploys automatically on every push to `master`. The server reads its port from the `PORT` environment variable (`server.port=${PORT:8080}`), so the same build runs locally and in the cloud.

## Limitations

- Thresholds (0.5 / 0.3 / 0) are fixed rules, not calibrated against field data.
- Tides change how much water sits under the mangrove canopy and how much mud is exposed, which affects NDVI and the water/land split.
- The analysis covers one ~10 × 11 km area and two dates.
- The images are on a UTM grid while the web map uses latitude/longitude, so overlays can be offset by up to ~75 m at their edges.
- The free hosting plan sleeps after 15 minutes without visitors, so the first request afterwards is slow.

## Next steps

- Unit tests (JUnit) for NDVI, change detection and patch finding
- Yearly analysis from 2019 to 2025 with a loss-per-year chart
- Refine the classification using distance to water, to separate riverbank mud from inland clearing
- Let users choose any area and date range, with automatic image download

---

Contains modified Copernicus Sentinel data (2019, 2025).

*Built as a learning project, with the help of Claude (AI)*