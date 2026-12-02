package org.ebtic.geotools.network;

import org.geotools.api.data.FeatureReader;
import org.geotools.api.data.Query;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.feature.simple.SimpleFeatureType;
import org.geotools.data.store.ContentEntry;
import org.geotools.data.store.ContentFeatureSource;
import org.geotools.data.store.ContentState;
import org.geotools.feature.simple.SimpleFeatureBuilder;
import org.geotools.feature.simple.SimpleFeatureTypeBuilder;
import org.geotools.geometry.jts.JTSFactoryFinder;
import org.geotools.geometry.jts.ReferencedEnvelope;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.LineString;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

public class NetworkLinkFeatureSource  extends ContentFeatureSource {

    private final SimpleFeatureBuilder builder;
    private final GeometryFactory geometryFactory;
    private final Map<String, NetworkLink> linkMap;

    /**
     * Creates the new feature source from a query.
     *
     * <p>The <tt>query</tt> is taken into account for any operations done against the feature source. For example, when
     * getReader(Query) is called the query specified is "joined" to the query specified in the constructor. The
     * <tt>query</tt> parameter may be <code>null</code> to specify that the feature source represents the entire set of
     * features.
     *
     * @param entry
     * @param query
     */
    public NetworkLinkFeatureSource(ContentEntry entry, Query query) {
        super(entry, query);
        SimpleFeatureType featureType = buildFeatureType();
        builder = new SimpleFeatureBuilder(featureType);
        geometryFactory = JTSFactoryFinder.getGeometryFactory(null);

        NetworkDataStore store = (NetworkDataStore) entry.getDataStore();
        linkMap = store.parser.linkMap;
    }

    @Override
    protected ReferencedEnvelope getBoundsInternal(Query query) throws IOException {
        return null;
    }

    @Override
    protected int getCountInternal(Query query) throws IOException {
        return linkMap.size();
    }

    @Override
    protected FeatureReader<SimpleFeatureType, SimpleFeature> getReaderInternal(Query query) throws IOException {
        // tx
        // entry
        // featureType
        // count
        // bounds
        // batchFeatureEvent
        // listeners
        // transactionState
        final ContentState state = getState();
        final List<String> ids = new ArrayList<>(linkMap.keySet());

        return new FeatureReader<>() {

            private int index = 0;

            @Override
            public SimpleFeatureType getFeatureType() {
                return state.getFeatureType();
            }

            @Override
            public SimpleFeature next() throws IllegalArgumentException, NoSuchElementException {
                String id = ids.get(index++);
                NetworkLink nl = linkMap.get(id);
                Map<String, String> attributes = nl.attributes();

                for (String name : attributes.keySet())
                    builder.set(name, attributes.get(name));
                builder.set("Geometry", geometryFactory.createLineString(nl.coordinates()));

                return builder.buildFeature(nl.id());
            }

            @Override
            public boolean hasNext() {
                return index < ids.size();
            }

            @Override
            public void close() {

            }
        };
    }

    @Override
    protected SimpleFeatureType buildFeatureType() {
        NetworkDataStore store = (NetworkDataStore) this.entry.getDataStore();
        NetworkParser parsed = store.parse(this.entry.getName());
        SimpleFeatureTypeBuilder builder = new SimpleFeatureTypeBuilder();

        builder.setName(this.entry.getName());
        builder.add("Geometry", LineString.class);

        Set<String> nodeAttributes = parsed.linkAttributes;
        for (String name : nodeAttributes)
            builder.add(name, String.class);

        return builder.buildFeatureType();
    }
}
