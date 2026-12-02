package org.ebtic.geotools.network;

import org.jgrapht.graph.DefaultEdge;
import org.locationtech.jts.geom.Coordinate;

import java.util.Map;

public class NetworkLink extends DefaultEdge {
    private final String id;
    private final Coordinate[] coordinates;
    private final Map<String, String> attributes;

    public NetworkLink(String id, NetworkNode source, NetworkNode target, Coordinate[] waypoints, Map<String, String> attributes) {
        int t = 0;
        this.id = id;
        this.attributes = attributes;
        this.coordinates = new Coordinate[waypoints.length+2];

        coordinates[t++] = source.coordinate();
        for(int i=0; i<waypoints.length; ++i)
            coordinates[t++] = waypoints[i];
        coordinates[t] = target.coordinate();
    }

    public String id() {
        return id;
    }

    public String type() {
        return (String) attributes.get("type");
    }

    public Map<String, String> attributes() {
        return attributes;
    }

    public Coordinate[] coordinates() {
        return coordinates;
    }
}
