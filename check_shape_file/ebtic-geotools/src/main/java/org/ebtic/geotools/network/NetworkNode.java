package org.ebtic.geotools.network;

import org.locationtech.jts.geom.Coordinate;

import java.util.Map;

public class NetworkNode {
    private final String id;
    private final Coordinate coordinate;
    private final Map<String, String> attributes;

    public NetworkNode(String id, Coordinate coordinate, Map<String, String> attributes) {
        this.id = id;
        this.coordinate = coordinate;
        this.attributes = attributes;
    }

    public String id() {
        return id;
    }

    public String type() {
        return (String) attributes.get("type");
    }

    public Coordinate coordinate() {
        return coordinate;
    }

    public Map<String, String> attributes() {
        return attributes;
    }
}
