package org.ebtic.geotools.corridors.impl.junction;

import org.ebtic.geotools.corridors.impl.ShapeUtils;
import org.ebtic.geotools.corridors.impl.junction.Chamfer;
import org.ebtic.geotools.corridors.impl.junction.Junction;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class BoundaryJunctions {

    public final LineString boundary;
    public final LineString expanded;
    public final LineString expandedWithJunctions;
    public final List<Chamfer> chamfers;

    public final List<Junction> nearJunctions;  // junctions near the chamfers
    public final List<Junction> farJunctions;   // junctions between the chamfers
    public final List<Junction> junctions;      // union of all junctions

    // boundary composed using ONLY near junction vertices
    // private LineString nearJunctionBoundary;    // boundary connecting ONLY the near junctions

    // -----------------------------------------------------------------------
    // Constructor
    // -----------------------------------------------------------------------

    public BoundaryJunctions(
        BoundaryChamfers boundaryChamfers,
        List<Junction> nearJunctions, List<Junction> farJunctions,
        LineString expandedWithJunctions
    ) {
        this.boundary = boundaryChamfers.boundary;
        this.expanded = boundaryChamfers.expanded;
        this.chamfers = boundaryChamfers.chamfers;

        this.nearJunctions = nearJunctions;
        this.farJunctions = farJunctions;
        this.junctions = new ArrayList<>();

        // union of all junctions
        this.junctions.addAll(nearJunctions);
        this.junctions.addAll(farJunctions);

        this.expandedWithJunctions = expandedWithJunctions;
    }

    public List<Point> points() {
        return junctions.stream().map(Junction::point).toList();
    }

    public List<LineString> outwards() {
        return junctions.stream().map(Junction::outward).toList();
    }

    public List<Point> nearPoints() {
        return nearJunctions.stream().map(Junction::point).toList();
    }

    public List<Point> farPoints() {
        return farJunctions.stream().map(Junction::point).toList();
    }

    public int size() {
        return junctions.size();
    }

    public List<LineString> segments() {
        List<LineString> segments = new ArrayList<>();
        Coordinate[] coords = expandedWithJunctions.getCoordinates();
        int n = junctions.size();

        // compose the list of 'LineString's necessary to connect the junctions
        // each 'LineString' start from a junction and connects the next one
        // If there are NO junctions, nothing is created
        // IF there is ONLY ONE junction, it is created a junction representing a loop

        if (n == 0)
            return Collections.emptyList();

        if (n == 1) {
            Junction js = junctions.get(0);
            int cs = ShapeUtils.findCoordinateIndex(coords, js.coordinate, 0);

            Coordinate[] scoords = ShapeUtils.composeCoordinates(coords, cs, cs);
            LineString segment = expandedWithJunctions.getFactory().createLineString(scoords);

            segments.add(segment);
            return segments;
        }

        // sort 'junctions' based on the distance from the point 0 of 'expanded'
        // Note: each Junction is represented by 'index' and 'offset':
        //
        //  1) index if the index of the expanded's segment containing it and
        //  2) offset, is the offset from the starting vertex of the segment.
        //
        junctions.sort(new Comparator<Junction>() {
            @Override
            public int compare(Junction o1, Junction o2) {
                if (o1.index < o2.index) return -1;
                if (o1.index > o2.index) return +1;
                if (o1.offset < o2.offset) return -1;
                if (o1.offset > o2.offset) return +1;
                return 0;
            }
        });

        int p = n - 1; // previous
        for(int i=0; i<n; ++i){
            Junction js = junctions.get(p);
            Junction je = junctions.get(i);
            p = i;

            int cs = ShapeUtils.findCoordinateIndex(coords, js.coordinate, 0);
            int ce = ShapeUtils.findCoordinateIndex(coords, je.coordinate, cs);

            // strange cases!
            if (cs == -1 || ce == -1 || cs == ce) {
                continue;
            }

            Coordinate[] scoords = ShapeUtils.composeCoordinates(coords, cs, ce);
            LineString segment = expandedWithJunctions.getFactory().createLineString(scoords);

            segments.add(segment);
        }

        return segments;
    }

}
