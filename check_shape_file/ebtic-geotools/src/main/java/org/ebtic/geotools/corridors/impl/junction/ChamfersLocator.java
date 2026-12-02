package org.ebtic.geotools.corridors.impl.junction;

import jext.apache.logging.log4j.Logger;
import org.ebtic.geotools.corridors.impl.BoundaryExpander;
import org.ebtic.geotools.corridors.impl.Op;
import org.ebtic.geotools.corridors.impl.ShapeUtils;
import org.ebtic.geotools.corridors.impl.junction.Chamfer;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.LineString;

import java.util.ArrayList;
import java.util.List;

public class ChamfersLocator {

    private static Logger logger = Logger.getLogger(ChamfersLocator.class);

    // ----------------------------------------------------------------------
    //
    // ----------------------------------------------------------------------

    public static List<BoundaryChamfers> findChamferLocations(
        List<BoundaryExpander> expandedBoundaries,
        double maxChamferAngle
    ) {
        List<BoundaryChamfers> allChamferLocations = new ArrayList<>();

        for(BoundaryExpander expandedBoundary : expandedBoundaries) {
            BoundaryChamfers chamferLocations = findChamferLocations(expandedBoundary, maxChamferAngle);

            allChamferLocations.add(chamferLocations);
        }
        return allChamferLocations;
    }


    public static BoundaryChamfers findChamferLocations(BoundaryExpander expandedBoundary, double maxChamferAngle) {
        LineString boundary = expandedBoundary.boundary;
        Coordinate[] coords = boundary.getCoordinates();
        int l = coords.length - 1;      // coords[0] == coords[n-1]
        List<Chamfer> chamfers = new ArrayList<>();

        for(int i=0; i<l; ++i) {
            int p = Op.dec(i, l);       // prevous
            int s = Op.inc(i, l);       // successive

            double angle = ShapeUtils.internalAngle(coords[p], coords[i], coords[s]);
            if (angle > maxChamferAngle)
                continue;

            // logger.debugf("... [%d,%d,%d] %.2f [chamfer]", p,i,s, Math.toDegrees(angle));
            chamfers.add(new Chamfer(
                boundary,
                i,
                expandedBoundary.expanded,
                i+i
            ));
        }

        // IF, for some reason, the boundary has < 3 chamfers, the boundary is too smooth
        return new BoundaryChamfers(
            expandedBoundary,
            chamfers
        );
    }
}
