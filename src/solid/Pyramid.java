package solid;

import transforms.Col;
import transforms.Point3D;

public class Pyramid extends Solid {
    public Pyramid() {
        // podstava
        vertexBuffer.add(new Point3D(-0.5, -0.5, 0));   // v0
        vertexBuffer.add(new Point3D( 0.5, -0.5, 0));   // v1
        vertexBuffer.add(new Point3D( 0.5,  0.5, 0));   // v2
        vertexBuffer.add(new Point3D(-0.5,  0.5, 0));   // v3
        // špička
        vertexBuffer.add(new Point3D(0, 0, 1));         // v4

        // hrany podstavy
        addEdge(0, 1);
        addEdge(1, 2);
        addEdge(2, 3);
        addEdge(3, 0);
        // hrany ke špičce
        addEdge(0, 4);
        addEdge(1, 4);
        addEdge(2, 4);
        addEdge(3, 4);

        color = new Col(0xFFFFFF);
    }
}