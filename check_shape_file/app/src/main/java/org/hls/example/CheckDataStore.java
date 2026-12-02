package org.hls.example;

import org.geotools.api.data.FeatureSource;
import org.geotools.api.data.FileDataStore;
import jext.geotools.api.data.FileDataStoreFinder;
import org.geotools.api.data.SimpleFeatureSource;
import org.geotools.data.simple.SimpleFeatureCollection;
import org.geotools.data.simple.SimpleFeatureIterator;
import org.geotools.feature.FeatureCollection;

import java.io.File;
import java.io.IOException;
import java.util.List;

public class CheckDataStore {

    private static final File EBTIC_ROOT = new File("D:\\Projects.ebtic\\project.ftth.data");


    public static void main(String[] args) throws Exception {
        File networkFile = new
            // File(EBTIC_ROOT, "EbticDATA\\AlAinMMR1-clean.xml")
            File(EBTIC_ROOT, "EbticDATA\\Collaboration\\sectorComb2.xml")
            ;

        // NetworkParse np = new NetworkParse();
        // np.parse(networkFile);
        FileDataStore store = FileDataStoreFinder.getDataStore(networkFile, "NetworkNode");
        System.out.println(List.of(store.getTypeNames()));

        SimpleFeatureSource fs = store.getFeatureSource();
        SimpleFeatureCollection featureCollection = fs.getFeatures();

        for(SimpleFeatureIterator fit = featureCollection.features(); fit.hasNext(); ) {
            Object f = fit.next();
        }

        System.out.printf("ok");
    }

    public static void main1(String[] args) throws IOException {
        File polygonsFile =
            new File(EBTIC_ROOT, "EbticDATA/Dubai/Jumeirah Village/PARCEL.shp")
            // new File(EBTIC_ROOT, "EbticDATA/Etisalat/Greenfield/NorthernEmirates/From Hashim/yasmeenShape/yasmeen.shp")
            // new File(EBTIC_ROOT, "EbticDATA/Etisalat/Greenfield/NorthernEmirates/From Hashim/ALSEYOUH2468/revised/Al_Seyouh_2468.shp")
            // new File(EBTIC_ROOT, "EbticDATA/Etisalat/Greenfield/NorthernEmirates/From Hashim/ZUBAIR/ZUBAIR.shp")
            // new File(EBTIC_ROOT, "EbticDATA\\MasterPlan\\Latest\\RAK-ORM\\RAK-ORM\\parcel.shp")
            // new File(EBTIC_ROOT, "EbticDATA\\MasterPlan\\Latest\\EC-ODD\\EC-ODD\\parcel.shp")
            // new File(EBTIC_ROOT, "EbticDATA\\MasterPlan\\Latest\\WC-OAM\\WC-OAM\\parcel.shp")

            // ONLY lines
            // new File(EBTIC_ROOT, "EbticDATA\\MasterPlan\\Latest\\AUH-OHY\\base_line.shp");
            // new File(EBTIC_ROOT, "EbticDATA\\MasterPlan\\Latest\\WC-OMN\\WC-OMN1\\base_line.shp");
            ;

        FileDataStore store = FileDataStoreFinder.getDataStore(polygonsFile);

        System.out.println(store.getTypeNames());
    }
}
