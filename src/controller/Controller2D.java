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
    private boolean polygonMode = false;


    public Controller2D(Panel panel) {
        this.panel = panel;
        this.rasterizer = new LineRasterizerDDA(panel.getRaster());
        this.polygonRasterizer = new PolygonRasterizer(rasterizer);
        initListeners();
    }

    private void initListeners() {
        MouseAdapter mouse = new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                if (polygonMode) {
                    drawPolygonPreview(e.getX(),e.getY());
                }
                else {
                    startX = e.getX();
                    startY = e.getY();
                }
            }

            @Override
            public void mouseDragged(MouseEvent e){
                if (polygonMode) {
                    drawPolygonPreview(e.getX(),e.getY());
                }
                else {
                    drawScene();
                    Point konec = getEndPoint(e);
                    rasterizer.rasterize(startX,startY, konec.getX(), konec.getY());
                    panel.repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e){
                if (polygonMode){
                    polygon.addPoint(new Point(e.getX(), e.getY()));
                    drawScene();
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
                    drawScene();
                }
                if(e.getKeyCode() == KeyEvent.VK_P){
                    polygonMode = true;
                }
                if(e.getKeyCode() == KeyEvent.VK_L){
                    polygonMode = false;
                }
            }
        });
    }

    private void drawScene() {
        panel.getRaster().clear();
        for (Line line : lines) {
            rasterizer.rasterize(line.getX1(), line.getY1(), line.getX2(), line.getY2());
        }
        polygonRasterizer.rasterize(polygon);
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
