package controller;


import clip.CohenSutherland;
import clip.PolygonClipper;
import model.Line;
import model.Point;
import model.Polygon;
import rasterize.*;
import view.Panel;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;


public class Controller2D {
    private final Panel panel;
    private final LineRasterizer rasterizer;
    private final List<Line> lines = new ArrayList<>();
    private int startX, startY;
    private final Polygon polygon = new Polygon();
    private final PolygonRasterizer polygonRasterizer;
    private final SeedFiller seedFiller;
    private final List<Point> seeds = new ArrayList<>();

    private static final int CLIP_X_MIN = 200, CLIP_Y_MIN = 150, CLIP_X_MAX = 600, CLIP_Y_MAX = 450;
    private static final int COLOR_LINE = 0xFFFFFF;
    private static final int COLOR_SEED_FILL = 0x00FF00;
    private static final int COLOR_CLIP_POLYGON = 0x00FFFF;
    private static final int COLOR_SCANLINE_FILL = 0xFFFF00;
    private static final int COLOR_CLIP_BORDER = 0x0000FF;
    private static final int COLOR_CLIPPED = 0XFF0000;
    private static final int COLOR_NOT_CLIPPED = 0X808080;




    private enum Mode {LINE, POLYGON, FILL}

    private Mode mode = Mode.LINE;
    private boolean borderMode;
    private final CohenSutherland clipper = new CohenSutherland(CLIP_X_MIN, CLIP_Y_MIN, CLIP_X_MAX, CLIP_Y_MAX);
    private boolean clipMode = false;
    private final Polygon clipPolygon = new Polygon();
    private final PolygonClipper polygonClipper;
    private final ScanLineFiller scanLineFiller;
    private boolean scanLineMode = false;


    public Controller2D(Panel panel) {
        this.panel = panel;
        this.rasterizer = new LineRasterizerDDA(panel.getRaster());
        this.polygonRasterizer = new PolygonRasterizer(rasterizer);
        this.seedFiller = new SeedFiller(panel.getRaster());
        clipPolygon.addPoint(new Point(400, 120));
        clipPolygon.addPoint(new Point(620, 260));
        clipPolygon.addPoint(new Point(540, 480));
        clipPolygon.addPoint(new Point(260, 480));
        clipPolygon.addPoint(new Point(180, 260));
        this.polygonClipper = new PolygonClipper(clipPolygon);
        this.scanLineFiller = new ScanLineFiller(panel.getRaster());
        initListeners();
    }

    private void initListeners() {
        MouseAdapter mouse = new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                if (mode == Mode.POLYGON) {
                    drawPolygonPreview(e.getX(), e.getY());
                } else if (mode == Mode.FILL) {
                    seeds.add(new Point(e.getX(), e.getY()));
                    drawScene();
                } else {
                    startX = e.getX();
                    startY = e.getY();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (mode == Mode.POLYGON) {
                    drawPolygonPreview(e.getX(), e.getY());
                } else if (mode == Mode.FILL) {
                    return;
                } else {
                    drawScene();
                    Point end = getEndPoint(e);
                    rasterizer.rasterize(startX, startY, end.getX(), end.getY());
                    panel.repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (mode == Mode.POLYGON) {
                    polygon.addPoint(new Point(e.getX(), e.getY()));
                    drawScene();
                } else if (mode == Mode.FILL) {
                    return;
                } else {
                    Point end = getEndPoint(e);
                    Line line = new Line(startX, startY, end.getX(), end.getY());
                    lines.add(line);
                    drawScene();
                }
            }
        };
        panel.addMouseListener(mouse);
        panel.addMouseMotionListener(mouse);

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_C) {
                    lines.clear();
                    polygon.clear();
                    seeds.clear();
                    mode = Mode.LINE;
                    borderMode = false;
                    clipMode = false;
                    scanLineMode = false;
                    drawScene();
                }
                if (e.getKeyCode() == KeyEvent.VK_P) {
                    mode = Mode.POLYGON;
                }
                if (e.getKeyCode() == KeyEvent.VK_L) {
                    mode = Mode.LINE;
                }
                if (e.getKeyCode() == KeyEvent.VK_F) {
                    mode = Mode.FILL;
                }
                if (e.getKeyCode() == KeyEvent.VK_B) {
                    borderMode = !borderMode;
                    drawScene();
                }
                if (e.getKeyCode() == KeyEvent.VK_K) {
                    clipMode = !clipMode;
                    seeds.clear();
                    drawScene();
                }
                if (e.getKeyCode() == KeyEvent.VK_S) {
                    scanLineMode = !scanLineMode;
                    drawScene();
                }
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();
        rasterizer.setColor(COLOR_LINE);

        if (clipMode) {
            rasterizer.setColor(COLOR_CLIP_BORDER);
            rasterizer.rasterize(CLIP_X_MIN, CLIP_Y_MIN, CLIP_X_MAX, CLIP_Y_MIN);
            rasterizer.rasterize(CLIP_X_MAX, CLIP_Y_MIN, CLIP_X_MAX, CLIP_Y_MAX);
            rasterizer.rasterize(CLIP_X_MAX, CLIP_Y_MAX, CLIP_X_MIN, CLIP_Y_MAX);
            rasterizer.rasterize(CLIP_X_MIN, CLIP_Y_MAX, CLIP_X_MIN, CLIP_Y_MIN);

            for (Line line : lines) {
                rasterizer.setColor(COLOR_NOT_CLIPPED);
                rasterizer.rasterize(line.getX1(), line.getY1(), line.getX2(), line.getY2());

                Line clipped = clipper.clip(line);
                if (clipped != null) {
                    rasterizer.setColor(COLOR_CLIPPED);
                    rasterizer.rasterize(clipped.getX1(), clipped.getY1(), clipped.getX2(), clipped.getY2());
                }
            }
            rasterizer.setColor(COLOR_LINE);
        } else {
            for (Line line : lines) {
                rasterizer.rasterize(line.getX1(), line.getY1(), line.getX2(), line.getY2());
            }
        }

        if (clipMode) {
            rasterizer.setColor(COLOR_CLIP_POLYGON);
            polygonRasterizer.rasterize(clipPolygon);
            rasterizer.setColor(COLOR_NOT_CLIPPED);
            polygonRasterizer.rasterize(polygon);
            rasterizer.setColor(COLOR_CLIPPED);
            polygonRasterizer.rasterize(polygonClipper.clip(polygon));
            rasterizer.setColor(COLOR_LINE);
        } else {
            if (scanLineMode) {
                scanLineFiller.fill(polygon, COLOR_SCANLINE_FILL);
            }
            polygonRasterizer.rasterize(polygon);
        }

        for (Point seed : seeds) {
            if (borderMode) {
                seedFiller.fillBorder(seed.getX(), seed.getY(), COLOR_SEED_FILL, COLOR_LINE);
            } else {
                seedFiller.fillBackground(seed.getX(), seed.getY(), COLOR_SEED_FILL);
            }
        }

        panel.repaint();
    }

    private void drawPolygonPreview(int x, int y) {
        polygon.addPoint(new Point(x, y));
        drawScene();
        polygon.removeLastPoint();
    }

    private Point getEndPoint(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();

        if (!e.isShiftDown()) {
            return new Point(x, y);
        }

        int dx = x - startX;
        int dy = y - startY;
        int adx = Math.abs(dx);
        int ady = Math.abs(dy);

        double horizontal = ady;
        double vertical = adx;
        double diagonal = Math.abs(adx - ady) / Math.sqrt(2);

        if (horizontal <= vertical && horizontal <= diagonal) {
            return new Point(x, startY);
        } else if (vertical <= diagonal) {
            return new Point(startX, y);
        } else {
            int d = (adx + ady) / 2;
            return new Point(startX + Integer.signum(dx) * d,
                    startY + Integer.signum(dy) * d);
        }
    }
}
