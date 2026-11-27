package rasterize;

import model.Polygon;
import model.Point;


public class PolygonRasterizer {
    private final LineRasterizer lineRasterizer;

    public PolygonRasterizer(LineRasterizer rasterizer){
        this.lineRasterizer = rasterizer;
    }

    public void rasterize(Polygon polygon){
        int velikost = polygon.size();
        if (polygon.size() < 2) {
            return;
        }

        for (int i = 0; i < velikost; i++) {
            Point a = polygon.getPoint(i);
            Point b = polygon.getPoint((i + 1) %velikost);
            lineRasterizer.rasterize(a.getX(), a.getY(), b.getX(), b.getY());
        }
    }
}
