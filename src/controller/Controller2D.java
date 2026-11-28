package controller;


import model.Point;
import model.Polygon;
import rasterize.PolygonRasterizer;
import view.Panel;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import rasterize.LineRasterizer;
import rasterize.LineRasterizerDDA;
import rasterize.SeedFiller;
import model.Line;
import java.util.List;
import java.util.ArrayList;



public class Controller2D {
    private final Panel panel;
    private final LineRasterizer rasterizer;
    private final List<Line> lines = new ArrayList<>();
    private int startX, startY;
    private final Polygon polygon = new Polygon();
    private final PolygonRasterizer polygonRasterizer;
    private final SeedFiller seedFiller;
    private final List<Point> seeds = new ArrayList<>();
    private enum Mode { LINE, POLYGON, FILL };
    private Mode mode = Mode.LINE;
    private boolean borderMode;


    public Controller2D(Panel panel) {
        this.panel = panel;
        this.rasterizer = new LineRasterizerDDA(panel.getRaster());
        this.polygonRasterizer = new PolygonRasterizer(rasterizer);
        this.seedFiller = new SeedFiller(panel.getRaster());
        initListeners();
    }

    private void initListeners() {
        MouseAdapter mouse = new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                if (mode == Mode.POLYGON) {
                    drawPolygonPreview(e.getX(),e.getY());
                } else if (mode == Mode.FILL) {
                    seeds.add(new Point(e.getX(), e.getY()));
                    drawScene();
                } else {
                    startX = e.getX();
                    startY = e.getY();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e){
                if (mode == Mode.POLYGON) {
                    drawPolygonPreview(e.getX(),e.getY());
                } else if (mode == Mode.FILL) {
                    return;
                } else {
                    drawScene();
                    Point konec = getEndPoint(e);
                    rasterizer.rasterize(startX,startY, konec.getX(), konec.getY());
                    panel.repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e){
                if (mode == Mode.POLYGON){
                    polygon.addPoint(new Point(e.getX(), e.getY()));
                    drawScene();
                }
                else if (mode == Mode.FILL) {
                    return;
                }
                else {
                    Point konec = getEndPoint(e);
                    Line line = new Line(startX,startY, konec.getX(), konec.getY());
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
                if(e.getKeyCode() == KeyEvent.VK_C){
                    lines.clear();
                    polygon.clear();
                    seeds.clear();
                    drawScene();
                }
                if(e.getKeyCode() == KeyEvent.VK_P){
                    mode = Mode.POLYGON;
                }
                if(e.getKeyCode() == KeyEvent.VK_L){
                    mode = Mode.LINE;
                }
                if(e.getKeyCode() == KeyEvent.VK_F){
                    mode = Mode.FILL;
                }
                if(e.getKeyCode() == KeyEvent.VK_B){
                    borderMode = !borderMode;
                }
            }
        });
    }

    private void drawScene() {
        rasterizer.setColor(0xFFFFFF);
        panel.getRaster().clear();
        for (Line line : lines) {
            rasterizer.rasterize(line.getX1(), line.getY1(), line.getX2(), line.getY2());
        }
        polygonRasterizer.rasterize(polygon);

        for (Point seed : seeds) {
            if (borderMode) {
                seedFiller.fillBorder(seed.getX(), seed.getY(), 0x00FF00, 0xFFFFFF);
            } else {
                seedFiller.fillBackground(seed.getX(), seed.getY(), 0x00FF00);
            }
        }
        panel.repaint();
    }
    private void drawPolygonPreview(int x, int y) {
        polygon.addPoint(new Point(x, y));
        drawScene();
        polygon.removeLastPoint();
    }

    private Point getEndPoint(MouseEvent e){
        int x = e.getX();
        int y = e.getY();

        if (!e.isShiftDown()) {
            return new Point(x,y);
        }

        int dx = x - startX;
        int dy = y - startY;
        int adx = Math.abs(dx);
        int ady = Math.abs(dy);

        double vodorovna = ady;
        double svisla = adx;
        double uhlopricna = Math.abs(adx - ady) / Math.sqrt(2);

        if (vodorovna <= svisla && vodorovna <= uhlopricna) {
            return new Point(x, startY);
        } else if (svisla <= uhlopricna) {
            return new Point(startX, y);
        } else {
            int d = (adx + ady) / 2;
            return new Point(startX + Integer.signum(dx) * d,
                    startY + Integer.signum(dy) * d);
        }
    }
}
