/**
 * Rasterizace úsečky algoritmem DDA (Digital Differential Analyzer).
 */
package rasterize;

import raster.Raster;

public class LineRasterizerDDA extends LineRasterizer {
    public LineRasterizerDDA(Raster raster) {
        super(raster);
    }

    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {
        int dx = x2 - x1;
        int dy = y2 - y1;
        int stepCount = Math.max(Math.abs(dx), Math.abs(dy));
        double x = x1;
        double y = y1;
        double xInc = (double) dx / stepCount;
        double yInc = (double) dy / stepCount;

        if (stepCount == 0) {
            raster.setPixel(x1, y1, color);
            return;
        }

        for (int i = 0; i <= stepCount; i++) {
            raster.setPixel((int) Math.round(x), (int) Math.round(y), color);
            x = x + xInc;
            y = y + yInc;
        }
    }
}
