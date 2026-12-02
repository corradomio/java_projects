package jext.geotools.api.data;

import org.geotools.api.data.FileDataStore;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Map;

public abstract class FileDataStoreFinder {
    public static FileDataStore getDataStore(File file) throws IOException {
        return org.geotools.api.data.FileDataStoreFinder.getDataStore(file);
    }

    public static FileDataStore getDataStore(URL url) throws IOException {
        return org.geotools.api.data.FileDataStoreFinder.getDataStore(url);
    }

    public static FileDataStore getDataStore(File file, String content) throws IOException, URISyntaxException {
        String uri = String.format("file:/%s?content=%s", file.getAbsolutePath().replace('\\', '/'), content);
        URL url = new URI(uri).toURL();
        return org.geotools.api.data.FileDataStoreFinder.getDataStore(url);
    }

    public static FileDataStore getDataStore(File file, Map<String, Object> attributes) throws IOException, URISyntaxException {
        String query = toQuery(attributes);
        String uri = String.format("file:/%s%s", file.getAbsolutePath().replace('\\', '/'), query);
        URL url = new URI(uri).toURL();
        return org.geotools.api.data.FileDataStoreFinder.getDataStore(url);
    }

    private static String toQuery(Map<String, Object> attributes) {
        if (attributes.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        boolean first = true;
        for(Map.Entry<String, Object> entry : attributes.entrySet()) {
            sb.append(first ? "?" : "&");
            sb.append(entry.getKey()).append("=").append(entry.getValue().toString());
            first = false;
        }
        return sb.toString();
    }
}
