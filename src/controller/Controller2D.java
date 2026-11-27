package controller;


import model.Point;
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


    public Controller2D(Panel panel) {
        this.panel = panel;
        this.rasterizer = new LineRasterizerDDA(panel.getRaster());
        initListeners();
    }

    private void initListeners() {
        MouseAdapter mouse = new MouseAdapter() {

            @Override
            public void mousePressed(MouseEvent e) {
                startX = e.getX();
                startY = e.getY();
            }

            @Override
            public void mouseDragged(MouseEvent e){
                drawScene();
                Point konec = getEndPoint(e);
                rasterizer.rasterize(startX,startY, konec.getX(), konec.getY());
                panel.repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e){
                Point konec = getEndPoint(e);
                Line line = new Line(startX,startY, konec.getX(), konec.getY());
                lines.add(line);
                drawScene();
            }
        };
        panel.addMouseListener(mouse);
        panel.addMouseMotionListener(mouse);

        panel.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode() == KeyEvent.VK_C){
                    lines.clear();
                    drawScene();
                }

            }
        });



    }

    private void drawScene() {
        panel.getRaster().clear();
        for (Line line : lines) {
            rasterizer.rasterize(line.getX1(), line.getY1(), line.getX2(), line.getY2());
        }
        panel.repaint();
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
