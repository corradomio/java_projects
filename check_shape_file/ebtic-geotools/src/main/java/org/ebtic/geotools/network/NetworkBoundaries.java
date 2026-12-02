package org.ebtic.geotools.network;

import org.locationtech.jts.geom.Coordinate;

import java.util.Map;

public class NetworkBoundaries {

    private final String id;
    private final Coordinate[] waypoints;
    private final Map<String, Object> attributes;

    public NetworkBoundaries(String id, Coordinate[] waypoints, Map<String, Object> attributes) {
        this.id = id;
        this.waypoints = waypoints;
        this.attributes = attributes;
    }
}
