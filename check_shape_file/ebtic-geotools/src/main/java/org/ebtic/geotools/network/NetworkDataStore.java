package org.ebtic.geotools.network;

import org.geotools.api.data.FeatureReader;
import org.geotools.api.data.FeatureWriter;
import org.geotools.api.data.FileDataStore;
import org.geotools.api.data.Query;
import org.geotools.api.data.SimpleFeatureSource;
import org.geotools.api.data.Transaction;
import org.geotools.api.feature.simple.SimpleFeature;
import org.geotools.api.feature.simple.SimpleFeatureType;
import org.geotools.api.feature.type.Name;
import org.geotools.api.filter.Filter;
import org.geotools.data.store.ContentDataStore;
import org.geotools.data.store.ContentEntry;
import org.geotools.data.store.ContentFeatureSource;
import org.geotools.feature.NameImpl;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

public class NetworkDataStore extends ContentDataStore implements FileDataStore {

    private static final Name NETWORK_NODE = new NameImpl("NetworkNode");
    private static final Name NETWORK_LINK = new NameImpl("NetworkLink");
    private static final Name NETWORK_PLOT = new NameImpl("NetworkPlot");

    private final File file;
    private final Map<String, String> attributes;
    private final Name content;
    final NetworkParser parser = new NetworkParser();

    public NetworkDataStore(File file, Map<String, ?> attributes) {
        this.file = file;
        this.attributes = (Map<String, String>) attributes;
        String content = this.attributes.getOrDefault("content", NETWORK_NODE.toString());
        if (NETWORK_NODE.toString().equals(content))
            this.content = NETWORK_NODE;
        else if (NETWORK_LINK.toString().equals(content))
            this.content = NETWORK_LINK;
        else if (NETWORK_PLOT.toString().equals(content))
            this.content = NETWORK_PLOT;
        else
            this.content = NETWORK_NODE;
    }

    @Override
    protected List<Name> createTypeNames() throws IOException {
        return List.of(content);
    }

    @Override
    protected ContentFeatureSource createFeatureSource(ContentEntry entry) throws IOException {
        // ContentEntry:
        //  typeName: Name
        //  state: Map
        //  dataStore: DataStore
        Name content = entry.getName();
        if (NETWORK_NODE.equals(content))
            return new NetworkNodeFeatureSource(entry, Query.ALL);
        if (NETWORK_LINK.equals(content))
            return new NetworkLinkFeatureSource(entry, Query.ALL);
        if (NETWORK_PLOT.equals(content))
            return new NetworkPlotFeatureSource(entry, Query.ALL);
        else
            return new NetworkNodeFeatureSource(entry, Query.ALL);
    }

    @Override
    public SimpleFeatureType getSchema() throws IOException {
        return null;
    }

    @Override
    public void updateSchema(SimpleFeatureType featureType) throws IOException {

    }

    @Override
    public SimpleFeatureSource getFeatureSource() throws IOException {
        return super.getFeatureSource(content);
    }

    @Override
    public FeatureReader<SimpleFeatureType, SimpleFeature> getFeatureReader() throws IOException {
        return null;
    }

    @Override
    public FeatureWriter<SimpleFeatureType, SimpleFeature> getFeatureWriter(Filter filter, Transaction transaction) throws IOException {
        return null;
    }

    @Override
    public FeatureWriter<SimpleFeatureType, SimpleFeature> getFeatureWriter(Transaction transaction) throws IOException {
        return null;
    }

    @Override
    public FeatureWriter<SimpleFeatureType, SimpleFeature> getFeatureWriterAppend(Transaction transaction) throws IOException {
        return null;
    }

    NetworkParser parse(Name name) {
        try {
            parser.parse(this.file, name.toString());
            return parser;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
