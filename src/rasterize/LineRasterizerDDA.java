package rasterize;

import raster.Raster;

public class LineRasterizerDDA extends LineRasterizer{
    private static final int BILA = 0xFFFFFF;
    public LineRasterizerDDA(Raster raster) {
        super(raster);
    }

    @Override
    public void rasterize(int x1, int y1, int x2, int y2) {
        int dx = x2-x1;
        int dy = y2-y1;
        int pocetKroku = Math.max(Math.abs(dx), Math.abs(dy));
        double x = x1;
        double y = y1;
        double xInc = (double)dx/pocetKroku;
        double yInc = (double)dy/pocetKroku;

        if (pocetKroku == 0) {
            raster.setPixel(x1, y1, BILA);
            return;
        }

        for (int i = 0; i <= pocetKroku; i++){
            raster.setPixel((int)Math.round(x),(int)Math.round(y),BILA);
            x = x+xInc;
            y = y+yInc;
        }
    }
}
