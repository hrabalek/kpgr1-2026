package rasterize;

import model.Point;
import model.Polygon;


public class PolygonRasterizer {
    private final LineRasterizer lineRasterizer;

    public PolygonRasterizer(LineRasterizer rasterizer) {
        this.lineRasterizer = rasterizer;
    }

    public void rasterize(Polygon polygon) {
        int size = polygon.size();
        if (polygon.size() < 2) {
            return;
        }

        for (int i = 0; i < size; i++) {
            Point a = polygon.getPoint(i);
            Point b = polygon.getPoint((i + 1) % size);
            lineRasterizer.rasterize(a.getX(), a.getY(), b.getX(), b.getY());
        }
    }
}
