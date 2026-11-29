package rasterize;

import raster.Raster;

public abstract class LineRasterizer {
    protected Raster raster;
    protected int color = 0xFFFFFF;

    public LineRasterizer(Raster raster) {
        this.raster = raster;
    }

    public abstract void rasterize(int x1, int y1, int x2, int y2);

    public void setColor(int color) {
        this.color = color;
    }
}
