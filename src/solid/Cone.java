package solid;

import transforms.Col;
import transforms.Point3D;

public class Cone extends Solid {
    public Cone(int segments) {
        double r = 0.5;

        for (int i = 0; i < segments; i++) {
            double angle = 2 * Math.PI * i / segments;
            vertexBuffer.add(new Point3D(r * Math.cos(angle), r * Math.sin(angle), 0));
        }
        // špička: index segments
        vertexBuffer.add(new Point3D(0, 0, 1));
        int apex = segments;

        for (int i = 0; i < segments; i++) {
            addEdge(i, (i + 1) % segments);
            addEdge(i, apex);
        }

        color = new Col(0xFFFFFF);
    }
}