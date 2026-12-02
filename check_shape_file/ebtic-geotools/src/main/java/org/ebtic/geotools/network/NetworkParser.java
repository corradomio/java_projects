package org.ebtic.geotools.network;

import org.jgrapht.Graph;
import org.jgrapht.alg.connectivity.ConnectivityInspector;
import org.jgrapht.graph.AsSubgraph;
import org.jgrapht.graph.SimpleGraph;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.util.Assert;
import org.w3c.dom.Attr;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

//
// XMLnetwork
// XMLnetwork/Network
// XMLnetwork/Network/Boundaries
// XMLnetwork/Network/Link
// XMLnetwork/Network/Node
// XMLnetwork/Network/Plot
//

/*
    It seems not all nodes are connected.
    The problem is: these not connected nodes are the 'waypoints' of edges?
 */

public class NetworkParser {
    
    private static final String ATTRIBUTES_AND_VALUES = "attributesAndValues";

    private final SimpleGraph<NetworkNode, NetworkLink> graph;
    final Map<String, NetworkNode> nodeMap = new HashMap<>();
    final Map<String, NetworkLink> linkMap = new HashMap<>();
    final Map<String, NetworkNode> plotMap = new HashMap<>();
    final Set<String> nodeAttributes = new HashSet<>();
    final Set<String> linkAttributes = new HashSet<>();
    final Set<String> plotAttributes = new HashSet<>();
    private final Map<String, NetworkBoundaries> boundariesMap = new HashMap<>();

    public NetworkParser() {
        this.graph = new SimpleGraph<>(NetworkLink.class);
    }

    public void parse(File file, String what) throws ParserConfigurationException, IOException, SAXException {
        composeGraph(file);
        composeGeometry();
    }

    // ----------------------------------------------------------------------
    // composeGraph
    // ----------------------------------------------------------------------

    private void composeGraph(File file) throws ParserConfigurationException, IOException, SAXException {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        Document doc = builder.parse(file);

        Element root = doc.getDocumentElement();
        NodeList networks = root.getChildNodes();
        for(int i=0; i<networks.getLength(); ++i) {
            Node n = networks.item(i);
            if (n.getNodeType() != Node.ELEMENT_NODE) continue;
            String tagName = ((Element)n).getTagName();
            if (!"Network".equals(tagName)) continue;

            parseNetwork((Element) n);
        }
    }

    private void parseNetwork(Element network) {
        // Node
        // Link
        // Plot
        // Boundaries
        NodeList nodeList = network.getElementsByTagName("Node");
        for(int i=0; i<nodeList.getLength(); ++i)
            parseNode((Element) nodeList.item(i));

        NodeList linkList = network.getElementsByTagName("Link");
        for(int i=0; i<linkList.getLength(); ++i)
            parseLink((Element) linkList.item(i));

        // 0+ in a file
        NodeList plotList = network.getElementsByTagName("Plot");
        for(int i=0; i<plotList.getLength(); ++i)
            parsePlot((Element) plotList.item(i));

        // 0 or 1 in a file
        NodeList boundariesList = network.getElementsByTagName("Boundaries");
        for(int i=0; i<boundariesList.getLength(); ++i)
            parseBoundaries((Element) boundariesList.item(i));
    }

    private void parseNode(Element node) {
        //<Node ID="" Type="EB" X="368873.50341796875" Y="2662004.2893066406"
        // ebticX="0.0" ebticY="0.0" ebticID="N877"
        // attributesAndValues="shp.ORIG_FID*878*shp.FID_EB_1*1757*shp.OBJECT_COD*BLD*shp.TYPE*EB"/>

        String id = node.getAttribute("ebticID");
        String type = node.getAttribute("Type");
        double x = Double.parseDouble(node.getAttribute("X"));
        double y = Double.parseDouble(node.getAttribute("Y"));
        Coordinate coordinate = new Coordinate(x, y);
        Map<String, String> attributes = parseAttributes(node.getAttribute(ATTRIBUTES_AND_VALUES));

        attributes.put("id", id);
        attributes.put("type", type);

        NetworkNode nn = new NetworkNode(id, coordinate, attributes);
        nodeMap.put(id, nn);
        graph.addVertex(nn);
        nodeAttributes.addAll(attributes.keySet());
    }

    private static Map<String, String> parseAttributes(String attributesAndValues) {
        // attributesAndValues="shp.ORIG_FID*878*shp.FID_EB_1*1757*shp.OBJECT_COD*BLD*shp.TYPE*EB"
        Map<String, String> attributes = new HashMap<>();
        if (attributesAndValues == null)
            return attributes;
        String[] parts = attributesAndValues.split("\\*");
        for (int i=0; i<parts.length-1; i+=2) {
            attributes.put(parts[i], parts[i+1]);
        }
        return attributes;
    }

    private void parseLink(Element link) {
        // <Link LENGTH="87.29261709885017" Type="CenterCorridor"
        // WAYPOINTS="(368129.8689998533,2661402.958669172);(368130.3623744776,2661401.8700537453);(368132.758577808,2661396.582907259);"
        // EbticStartID="N411"
        // EbticEndID="N410"
        // EbticID="E292"/>

        String id = link.getAttribute("EbticID");
        String type = link.getAttribute("Type");
        String sourceId = link.getAttribute("EbticStartID");
        String targetId = link.getAttribute("EbticEndID");
        Coordinate[] waypoints = parseWayPoints(link.getAttribute("WAYPOINTS"));

        Map<String, String> attributes = new HashMap<>();
        attributes.put("id", id);
        attributes.put("type", type);
        attributes.put("sourceId", sourceId);
        attributes.put("targetId", targetId);

        NetworkNode source = nodeMap.get(sourceId);
        NetworkNode target = nodeMap.get(targetId);

        if (source == null || target == null)
            return;

        NetworkLink nl = new NetworkLink(id, source, target, waypoints, attributes);
        linkMap.put(id, nl);
        graph.addEdge(source, target, nl);
        linkAttributes.addAll(attributes.keySet());
    }

    // Note: the waypoints aree INTERNAL vertices, EXCLUDING the coordinates
    // of source & target
    private static Coordinate[] parseWayPoints(String waypoints) {
        // WAYPOINTS="(368129.8689998533,2661402.958669172);(368130.3623744776,2661401.8700537453);(368132.758577808,2661396.582907259);"
        if (waypoints.isEmpty())
            return new Coordinate[0];

        boolean excludeLast = waypoints.endsWith(";");
        String[] parts = waypoints.split(";");
        int n = parts.length - (excludeLast ? 1 : 0);
        Coordinate[] coords = new Coordinate[n];

        for(int i=0; i<n; ++i) {
            String part = parts[i].trim();
            int len = part.length();
            int pos = part.indexOf(',');
            double x = Double.parseDouble(part.substring(1, pos));
            double y = Double.parseDouble(part.substring(pos+1, len-1));
            coords[i] = new Coordinate(x, y);
        }

        return coords;
    }

    private void parseBoundaries(Element boundaries) {
        // <Boundaries ID="N7336" NetworkID="N7336" Type="ExclusionBoundary"
        // Boundary="(482381.8421597645,2749589.292232515);(482263.72898795165,2749621.6520056142);(482255.6390446768,2749776.9789164914);(482140.7618501738,2749929.0698500588);(481815.5461305246,2750061.7449197667);(481877.0296994135,2750183.0940688895);(482237.8411694721,2750090.868715556);(482401.2580236242,2749917.743929474);(482448.17969461833,2749721.9673022227);(482448.17969461833,2749721.9673022227);(482381.8421597645,2749589.292232515);"
        // TotalBox="0" TotalEB="0" TotalJoint="0" TotalRJ="0" TotalStructurePlot="0"/>

        String id = boundaries.getAttribute("ID");
        String type = boundaries.getAttribute("Type");
        String networkId = boundaries.getAttribute("NetworkID");
        Coordinate[] waypoints = parseWayPoints(boundaries.getAttribute("WAYPOINTS"));

        Map<String, Object> attributes = new HashMap<>();
        attributes.put("id", id);
        attributes.put("type", type);
        attributes.put("networkId", networkId);

        NetworkBoundaries nb = new NetworkBoundaries(id, waypoints, attributes);
        boundariesMap.put(id, nb);
    }

    private static final Set<String> EXCLUDED_ATTRIBUTES = new HashSet<>(
        Arrays.asList("ID", "X", "Y", ATTRIBUTES_AND_VALUES, "ebticX", "ebticY")
    );

    private void parsePlot(Element plot) {
        // it is a 'node'
        // <Plot X="274508.0"
        //      Y="2697336.0" ebticX="274508.0" ebticY="2697336.0"
        //      Flat="0" Villa="0" Shop="0" Office="0" Others="0" ebticAdditionalConnections="0"/>
        // <Plot ID="166047" Block="SHS30" Plot="676"
        //      X="276172.558" Y="2692389.9021" ebticX="276172.558" ebticY="2692389.9021"
        //      Flat="0" Villa="0" Shop="0" Office="0" Others="0" ebticAdditionalConnections="0"
        //      associatedToEtisalatID="" associatedToEtisalatType=""
        //      attributesAndValues="shp.LPF_20*0*shp.BLOCK_NUMB*SHS30*shp.COMPLETION*0*shp.BRANCH_COD*AUH*shp.LAST_UPDAT*OKAMALI*shp.XSCALE*0.0*shp.OTHERS*0*shp.OLT_CODE*OSK*shp.SYMBOL*0*shp.ZOOM_SYMBO*0*shp.LAST_WORK_*0*shp.WORK_FLOW_*0*shp.LPF_5*0*shp.COMPLETI_1*0*shp.LPF_1*0*shp.ANGLE*0.0*shp.SUBTYPE*PLOTPT*shp.WORKING_AR*AUB604*shp.PLOT_NUMBE*676*shp.OFFICE*0*shp.FLAT*0*shp.TYPE*PLT*shp.FEATURE_ID*7975797*shp.SHOP*0*shp.OBJECTID*166047*shp.DP_NUMBER*0*shp.SUBDWG*0.0*shp.VILLA*0*shp.YSCALE*0.0*shp.JUNCTION*0"/>

        String id = plot.getAttribute("ID");
        if (id.isEmpty())
            id = String.valueOf(Objects.hash(plot.getAttribute("X"), plot.getAttribute("Y")));
        double x = Double.parseDouble(plot.getAttribute("X"));
        double y = Double.parseDouble(plot.getAttribute("Y"));
        Coordinate coordinate = new Coordinate(x, y);
        Map<String, String> attributes = parseAttributes(plot.getAttribute(ATTRIBUTES_AND_VALUES));

        attributes.put("id", id);
        attributes.put("type", "Plot");

        addOtherAttributes(attributes, plot);

        NetworkNode nn = new NetworkNode(id, coordinate, attributes);
        plotMap.put(id, nn);
        graph.addVertex(nn);
        plotAttributes.addAll(attributes.keySet());
    }

    private static void addOtherAttributes(Map<String, String> attributes, Element node) {
        NamedNodeMap nnm = node.getAttributes();
        for(int i=0; i<nnm.getLength(); ++i) {
            Attr attribute = (Attr) nnm.item(i);

            if (!EXCLUDED_ATTRIBUTES.contains(attribute.getName()))
                attributes.put(attribute.getName(), attribute.getValue());
        }
    }

    // ----------------------------------------------------------------------
    //
    // ----------------------------------------------------------------------

    private void composeGeometry() {
        ConnectivityInspector<NetworkNode, NetworkLink> ci = new ConnectivityInspector<>(this.graph);

        List<Set<NetworkNode>> cs = ci.connectedSets();

        for(Set<NetworkNode> nodes : cs) {
            if (nodes.size() == 1)
                continue;
            Graph<NetworkNode, NetworkLink> subgraph = new AsSubgraph<>(this.graph, nodes);
            Assert.isTrue(true);
        }
    }

}
