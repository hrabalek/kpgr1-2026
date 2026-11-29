package clip;

import model.Polygon;
import model.Point;

    public class PolygonClipper {
    private final Polygon clipPolygon;
    private final double orientation;

        public PolygonClipper(Polygon clipPolygon) {
            this.clipPolygon = clipPolygon;
            this.orientation = Math.signum(signedArea(clipPolygon));
        }

        public Polygon clip(Polygon subject) {
            Polygon output = subject;
            int n = clipPolygon.size();

            for (int i = 0; i < n; i++) {
                Point a = clipPolygon.getPoint(i);
                Point b = clipPolygon.getPoint((i + 1) % n);

                Polygon input = output;
                output = new Polygon();
                int m = input.size();
                if (m == 0) {
                    break;
                }

                for (int j = 0; j < m; j++) {
                    Point s = input.getPoint((j - 1 + m) % m);
                    Point e = input.getPoint(j);
                    boolean sIn = isInside(a, b, s);
                    boolean eIn = isInside(a, b, e);

                    if (sIn && eIn) {
                        output.addPoint(e);
                    } else if (sIn) {
                        output.addPoint(intersection(a, b, s, e));
                    } else if (eIn) {
                        output.addPoint(intersection(a, b, s, e));
                        output.addPoint(e);
                    }
                }
            }
            return output;
        }

        private double cross(Point a, Point b, Point p) {
            return (double) (b.getX() - a.getX()) * (p.getY() - a.getY())
                    - (double) (b.getY() - a.getY()) * (p.getX() - a.getX());
        }

        private boolean isInside(Point a, Point b, Point p) {
            return cross(a, b, p) * orientation >= 0;
        }

        // průsečík úsečky S→E s přímkou A→B
        private Point intersection(Point a, Point b, Point s, Point e) {
            double dx = b.getX() - a.getX();
            double dy = b.getY() - a.getY();
            double ex = e.getX() - s.getX();
            double ey = e.getY() - s.getY();

            double t = (dx * (a.getY() - s.getY()) - dy * (a.getX() - s.getX()))
                    / (dx * ey - dy * ex);

            return new Point((int) Math.round(s.getX() + t * ex),
                    (int) Math.round(s.getY() + t * ey));
        }

        private double signedArea(Polygon p) {
            double sum = 0;
            int n = p.size();
            for (int i = 0; i < n; i++) {
                Point a = p.getPoint(i);
                Point b = p.getPoint((i + 1) % n);
                sum += (double) a.getX() * b.getY() - (double) b.getX() * a.getY();
            }
            return sum / 2;
        }
    }
