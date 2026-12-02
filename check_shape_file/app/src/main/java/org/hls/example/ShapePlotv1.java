package org.hls.example;

import jext.jplotter.canvas.JPlotterFrame;
import jext.jplotter.renderables.Lines;
import jext.jplotter.renderables.Points;
import jext.jplotter.renderers.CompleteRenderer;
import org.geotools.api.data.FileDataStore;
import jext.geotools.api.data.FileDataStoreFinder;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.LineString;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;

import javax.swing.SwingUtilities;
import java.awt.Color;
import java.io.File;
import java.util.List;

public class ShapePlotv1 {

    private static final File EBTIC_ROOT = new File("D:\\Projects.ebtic\\project.ftth.data");

    public static void main(String[] args) throws Exception {
        // System.setProperty("org.lwjgl.librarypath", "D:\\Projects.github\\java_projects\\lwjgl\\bin-3.3.6");

        JPlotterFrame frame = new JPlotterFrame("Example Viz");

        CompleteRenderer content = frame.getContent();

        File polygonsFile =
            // XMLNetwork/Network
            // new File(EBTIC_ROOT, "EbticDATA\\Collaboration\\sectorComb2.xml")

            // XMLNetwork/PlanningResult
            new File(EBTIC_ROOT, "EbticDATA\\Etisalat\\existing network\\From _Naser\\FDH-1535\\Output-NoRC\\cableDesign.xml")
        ;

        // ------------------------------------------------------------------
        {
            FileDataStore nlstore = FileDataStoreFinder.getDataStore(polygonsFile, "NetworkLink");
            Lines lines = new Lines(Color.green, 1);

            SimpleFeatureCollection sfc = nlstore.getFeatureSource().getFeatures();
            for (SimpleFeatureIterator sfi = sfc.features(); sfi.hasNext(); ) {
                SimpleFeature f = sfi.next();
                LineString l = (LineString) f.getDefaultGeometry();

                double[][] xys = toCoords(l.getCoordinates());
                lines.addLineStrip(xys);
            }

            content.add(lines);
        }
        // ------------------------------------------------------------------
        {
            FileDataStore nnstore = FileDataStoreFinder.getDataStore(polygonsFile, "NetworkNode");
            Points points = new Points(Color.red, 0.5);

            SimpleFeatureCollection sfc = nnstore.getFeatureSource().getFeatures();
            for (SimpleFeatureIterator sfi = sfc.features(); sfi.hasNext(); ) {
                SimpleFeature f = sfi.next();
                Point p = (Point)f.getDefaultGeometry();

                points.addPoint(p.getX(), p.getY());
            }

            content.add(points);
        }
        // ------------------------------------------------------------------
        {
            FileDataStore nlstore = FileDataStoreFinder.getDataStore(polygonsFile, "NetworkPlot");
            Points points = new Points(Color.blue, 0.5);

            SimpleFeatureCollection sfc = nlstore.getFeatureSource().getFeatures();
            for (SimpleFeatureIterator sfi = sfc.features(); sfi.hasNext(); ) {
                SimpleFeature f = sfi.next();
                Point p = (Point)f.getDefaultGeometry();

                points.addPoint(p.getX(), p.getY());
            }

            content.add(points);
        }
        // ------------------------------------------------------------------

        frame.autoBounds();

        SwingUtilities.invokeLater(()->{
            // frame.pack(); // it is necessary to force the rectangle size computation
            frame.setVisible(true);
        });
    }

    private static double[][] toCoords(Coordinate[] coords) {
        double[][] xys = new double[coords.length][2];
        for(int i=0; i<coords.length; ++i) {
            xys[i][0] = coords[i].x;
            xys[i][1] = coords[i].y;
        }
        return xys;
    }

    private static void addPolygons(List<Polygon> ps, CompleteRenderer content, Color color, int thickness) {

        for(Polygon p : ps) {
            Coordinate[] coords = p.getCoordinates();
            int n =  coords.length;

            Lines lines = new  Lines(color, thickness);

            for(int i=0, j=n-1; i<coords.length; i++){
                Coordinate a = coords[j];
                Coordinate b = coords[i];
                lines.addSegment(a.x, a.y, b.x, b.y);
                j = i;
            }

            content.add(lines);
        }

    }

    private static void addLines(List<LineString> lss, CompleteRenderer content, Color color, int thickness) {

        for (LineString ls : lss) {
            // addLine(ls, content, color);
            Coordinate[] coords = ls.getCoordinates();

            Lines lines = new  Lines(color, thickness);

            for(int i=1, j=0; i<coords.length; i++){
                Coordinate a = coords[j];
                Coordinate b = coords[i];
                lines.addSegment(a.x, a.y, b.x, b.y);
                j = i;
            }

            content.add(lines);
        }
    }

}
