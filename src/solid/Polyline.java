package solid;

import transforms.Col;
import transforms.Point3D;

public class Polyline extends Solid {
    public Polyline(int rgb, Point3D... points) {
        for (Point3D p : points) {
            vertexBuffer.add(p);
        }
        for (int i = 0; i < points.length - 1; i++) {
            addEdge(i, i + 1);
        }
        color = new Col(rgb);
    }
}