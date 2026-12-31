package solid;

import transforms.Col;
import transforms.Point3D;

public class Sphere extends Solid {
    public Sphere(int stacks, int slices) {
        double r = 0.5;

        for (int i = 0; i <= stacks; i++) {
            double theta = Math.PI * i / stacks;
            for (int j = 0; j < slices; j++) {
                double phi = 2 * Math.PI * j / slices;
                vertexBuffer.add(new Point3D(
                        r * Math.sin(theta) * Math.cos(phi),
                        r * Math.sin(theta) * Math.sin(phi),
                        r * Math.cos(theta)));
            }
        }

        for (int i = 0; i <= stacks; i++) {
            for (int j = 0; j < slices; j++) {
                int current = i * slices + j;
                if (i > 0 && i < stacks) {
                    addEdge(current, i * slices + (j + 1) % slices);
                }
                if (i < stacks) {
                    addEdge(current, (i + 1) * slices + j);
                }
            }
        }

        color = new Col(0xFFFFFF);
    }
}