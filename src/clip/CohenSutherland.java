package clip;

import model.Line;

public class CohenSutherland {
    private static final int INSIDE = 0, LEFT = 1, RIGHT = 2, BOTTOM = 4, TOP = 8;
    private final int xMin, yMin, xMax, yMax;

    public CohenSutherland(int xMin, int yMin, int xMax, int yMax) {
        this.xMin = xMin;
        this.yMin = yMin;
        this.xMax = xMax;
        this.yMax = yMax;
    }

    private int computeCode(double x, double y) {
        int code = INSIDE;
        if (x < xMin) code |= LEFT;
        else if (x > xMax) code |= RIGHT;
        if (y < yMin) code |= TOP;
        else if (y > yMax) code |= BOTTOM;
        return code;
    }

    public Line clip(Line line) {
        double x1 = line.getX1(), y1 = line.getY1();
        double x2 = line.getX2(), y2 = line.getY2();
        int c1 = computeCode(x1, y1);
        int c2 = computeCode(x2, y2);

        while (true) {
            if ((c1 | c2) == 0) {
                return new Line((int) Math.round(x1), (int) Math.round(y1), (int) Math.round(x2), (int) Math.round(y2));
            }
            if ((c1 & c2) != 0) {
                return null;
            }

            int cOut = (c1 != 0) ? c1 : c2;
            double x, y;

            if ((cOut & TOP) != 0) {
                x = x1 + (x2 - x1) * (yMin - y1) / (y2 - y1);
                y = yMin;
            } else if ((cOut & BOTTOM) != 0) {
                x = x1 + (x2 - x1) * (yMax - y1) / (y2 - y1);
                y = yMax;
            } else if ((cOut & RIGHT) != 0) {
                y = y1 + (y2 - y1) * (xMax - x1) / (x2 - x1);
                x = xMax;
            } else {  // LEFT
                y = y1 + (y2 - y1) * (xMin - x1) / (x2 - x1);
                x = xMin;
            }

            if (cOut == c1) {
                x1 = x;
                y1 = y;
                c1 = computeCode(x1, y1);
            } else {
                x2 = x;
                y2 = y;
                c2 = computeCode(x2, y2);
            }
        }
    }
}