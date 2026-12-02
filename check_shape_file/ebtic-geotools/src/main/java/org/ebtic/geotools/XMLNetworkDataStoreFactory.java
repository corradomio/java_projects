package org.ebtic.geotools;

import org.ebtic.geotools.network.NetworkDataStore;
import org.geotools.api.data.DataStore;
import org.geotools.api.data.FileDataStore;
import org.geotools.api.data.FileDataStoreFactorySpi;
import org.geotools.util.KVP;
import org.geotools.util.URLs;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class XMLNetworkDataStoreFactory implements FileDataStoreFactorySpi {
    private static final String[] EXTENSIONS = {"xml"};
    public static final Param FILE_PARAM =
        new Param("file", File.class, "EBTIC Network file", true, null, new KVP(Param.EXT, "xml"));

    public XMLNetworkDataStoreFactory() {
        super();
    }

    @Override
    public DataStore createDataStore(Map<String, ?> params) throws IOException {
        File file = (File) FILE_PARAM.lookUp(params);
        return new NetworkDataStore(file, params);
    }

    @Override
    public String getDisplayName() {
        return "Network";
    }

    @Override
    public String getDescription() {
        return "EBTIC Network";
    }

    @Override
    public Param[] getParametersInfo() {
        return new Param[] {FILE_PARAM};
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public DataStore createNewDataStore(Map<String, ?> params) throws IOException {
        File file = (File) FILE_PARAM.lookUp(params);
        return new NetworkDataStore(file, params);
    }

    @Override
    public String[] getFileExtensions() {
        return EXTENSIONS;
    }

    @Override
    public boolean canProcess(URL url) {
        return true;
    }

    @Override
    public FileDataStore createDataStore(URL url) throws IOException {
        File file = URLs.urlToFile(url);
        Map<String, String> attributes = (parse(url.getQuery()));
        return new NetworkDataStore(file, attributes);
    }

    private static Map<String, String> parse(String query) {
        if (query == null || query.isEmpty())
            return Collections.emptyMap();

        Map<String, String> attributes = new HashMap<>();
        String[] parts = query.split("&");
        for(int i=0; i<parts.length; ++i) {
            if (parts[i].isEmpty()) continue;
            int pos = parts[i].indexOf('=');
            if (pos == -1)
                attributes.put(parts[i].trim(), "true");
            else
                attributes.put(
                    parts[i].substring(0, pos).trim(),
                    parts[i].substring(pos+1).trim()
                );
        }
        return attributes;
    }

    @Override
    public String getTypeName(URL url) throws IOException {
        return null;
    }
}
