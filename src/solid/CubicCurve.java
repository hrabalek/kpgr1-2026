package solid;

import transforms.Col;
import transforms.Cubic;
import transforms.Mat4;
import transforms.Point3D;

public class CubicCurve extends Solid {
    public CubicCurve(Mat4 baseMatrix, Point3D p1, Point3D p2, Point3D p3, Point3D p4,
                      int segments, int rgb) {
        Cubic cubic = new Cubic(baseMatrix, p1, p2, p3, p4);

        for (int i = 0; i <= segments; i++) {
            double t = (double) i / segments;
            vertexBuffer.add(cubic.compute(t));
        }
        for (int i = 0; i < segments; i++) {
            addEdge(i, i + 1);
        }

        color = new Col(rgb);
    }
}