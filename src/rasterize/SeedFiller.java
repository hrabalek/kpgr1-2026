package rasterize;

import model.Point;
import raster.Raster;

import java.util.ArrayDeque;

public class SeedFiller {
    private final Raster raster;

    public SeedFiller(Raster raster) {
        this.raster = raster;
    }

    public void fillBackground(int x, int y, int fillColor) {
        if (x < 0 || x >= raster.getWidth() || y < 0 || y >= raster.getHeight()) {
            return;
        }
        int background = (raster.getPixel(x, y));
        if (background == fillColor) {
            return;
        }
        ArrayDeque<Point> pixels = new ArrayDeque<>();
        pixels.push(new Point(x, y));
        while (!pixels.isEmpty()) {
            Point p = pixels.pop();
            int px = p.getX();
            int py = p.getY();

            if (px < 0 || px >= raster.getWidth() || py < 0 || py >= raster.getHeight()) {
                continue;
            }
            if (raster.getPixel(px, py) != background) {
                continue;
            }

            raster.setPixel(px, py, fillColor);
            pixels.push(new Point(px + 1, py));
            pixels.push(new Point(px - 1, py));
            pixels.push(new Point(px, py + 1));
            pixels.push(new Point(px, py - 1));
        }
    }

    public void fillBorder(int x, int y, int fillColor, int borderColor) {
        if (x < 0 || x >= raster.getWidth() || y < 0 || y >= raster.getHeight()) {
            return;
        }
        ArrayDeque<Point> pixels = new ArrayDeque<>();
        pixels.push(new Point(x, y));
        while (!pixels.isEmpty()) {
            Point p = pixels.pop();
            int px = p.getX();
            int py = p.getY();

            if (px < 0 || px >= raster.getWidth() || py < 0 || py >= raster.getHeight()) {
                continue;
            }
            if (raster.getPixel(px, py) == borderColor) {
                continue;
            }
            if (raster.getPixel(px, py) == fillColor) {
                continue;
            }

            raster.setPixel(px, py, fillColor);
            pixels.push(new Point(px + 1, py));
            pixels.push(new Point(px - 1, py));
            pixels.push(new Point(px, py + 1));
            pixels.push(new Point(px, py - 1));
        }


    }
}

