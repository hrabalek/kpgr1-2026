package rasterize;

import model.Line;
import model.Point;
import model.Polygon;
import raster.Raster;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ScanLineFiller {
    private final Raster raster;

    public ScanLineFiller(Raster raster) {
        this.raster = raster;
    }

    public void fill(Polygon polygon, int fillColor) {
        int n = polygon.size();
        if (n < 3) {
            return;
        }

        List<Line> edges = new ArrayList<>();
        int yMin = Integer.MAX_VALUE;
        int yMax = Integer.MIN_VALUE;

        for (int i = 0; i < n; i++) {
            Point a = polygon.getPoint(i);
            Point b = polygon.getPoint((i + 1) % n);

            yMin = Math.min(yMin, a.getY());
            yMax = Math.max(yMax, a.getY());

            if (a.getY() == b.getY()) {
                continue;
            }
            if (a.getY() < b.getY()) {
                edges.add(new Line(a.getX(), a.getY(), b.getX(), b.getY()));
            } else {
                edges.add(new Line(b.getX(), b.getY(), a.getX(), a.getY()));
            }
        }


        for (int y = yMin; y <= yMax; y++) {
            List<Double> intersections = new ArrayList<>();

            for (Line e : edges) {
                if (y >= e.getY1() && y < e.getY2()) {
                    double x = e.getX1()
                            + (double) (y - e.getY1()) * (e.getX2() - e.getX1())
                            / (e.getY2() - e.getY1());
                    intersections.add(x);
                }
            }

            Collections.sort(intersections);

            for (int i = 0; i + 1 < intersections.size(); i += 2) {
                int xStart = (int) Math.ceil(intersections.get(i));
                int xEnd = (int) Math.floor(intersections.get(i + 1));
                for (int x = xStart; x <= xEnd; x++) {
                    raster.setPixel(x, y, fillColor);
                }
            }
        }
    }
}
