package src.pacgame;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.File;
import java.io.IOException;
import java.util.Properties;

public class XMLConverter implements FileConverter {
    @Override
    public Properties convert(File file) {
        String xmlFilePath = file.getPath();
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document document = builder.parse(xmlFilePath);

            Properties properties = new Properties();

            Element root = document.getDocumentElement();
            NodeList rows = root.getElementsByTagName("row");

            StringBuilder pacManLocations = new StringBuilder();
            StringBuilder wallLocations = new StringBuilder();
            StringBuilder pillLocations = new StringBuilder();
            StringBuilder goldLocations = new StringBuilder();
            StringBuilder iceLocations = new StringBuilder();
            StringBuilder portalWhiteLocations = new StringBuilder();
            StringBuilder portalYellowLocations = new StringBuilder();
            StringBuilder portalDarkGrayLocations = new StringBuilder();
            StringBuilder portalDarkGoldLocations = new StringBuilder();
            StringBuilder tx5Locations = new StringBuilder();
            StringBuilder trollLocations = new StringBuilder();

            for (int i = 0; i < rows.getLength(); i++){
                Element row = (Element) rows.item(i);
                NodeList cells = row.getElementsByTagName("cell");

                for (int j = 0; j < cells.getLength(); j++){
                    Element cell = (Element) cells.item(j);
                    String value = cell.getTextContent();
                    String location = (j+1) + "," + (i+1);
                    switch (value) {
                        case "WallTile" -> wallLocations.append(location).append(";");
                        case "PillTile" -> pillLocations.append(location).append(";");
                        case "GoldTile" -> goldLocations.append(location).append(";");
                        case "IceTile" -> iceLocations.append(location).append(";");
                        case "PortalWhiteTile" -> portalWhiteLocations.append(location).append(";");
                        case "PortalYellowTile" -> portalYellowLocations.append(location).append(";");
                        case "PortalDarkGrayTile" -> portalDarkGrayLocations.append(location).append(";");
                        case "PortalDarkGoldTile" -> portalDarkGoldLocations.append(location).append(";");
                        case "TX5Tile" -> tx5Locations.append(location).append(";");
                        case "TrollTile" -> trollLocations.append(location).append(";");
                        case "PacTile" -> pacManLocations.append(location).append(";");
                        default -> {
                        }
                    }
                }
            }
            if (pacManLocations.length() > 0){
                pacManLocations.setLength(pacManLocations.length() - 1);
                properties.setProperty("PacMan.location", pacManLocations.toString());
            }
            if (wallLocations.length() > 0){
                wallLocations.setLength(wallLocations.length() - 1);
                properties.setProperty("Walls.location", wallLocations.toString());
            }
            if (pillLocations.length() > 0){
                pillLocations.setLength(pillLocations.length() - 1);
                properties.setProperty("Pills.location", pillLocations.toString());
            }
            if (goldLocations.length() > 0){
                goldLocations.setLength(goldLocations.length() - 1);
                properties.setProperty("Gold.location", goldLocations.toString());
            }
            if (iceLocations.length() > 0){
                iceLocations.setLength(iceLocations.length() - 1);
                properties.setProperty("Ice.location", iceLocations.toString());
            }
            if (portalWhiteLocations.length() > 0){
                portalWhiteLocations.setLength(portalWhiteLocations.length() - 1);
                properties.setProperty("PortalWhite.location", portalWhiteLocations.toString());
            }
            if (portalYellowLocations.length() > 0){
                portalYellowLocations.setLength(portalYellowLocations.length() - 1);
                properties.setProperty("PortalYellow.location", portalYellowLocations.toString());
            }
            if (portalDarkGrayLocations.length() > 0){
                portalDarkGrayLocations.setLength(portalDarkGrayLocations.length() - 1);
                properties.setProperty("PortalDarkgray.location", portalDarkGrayLocations.toString());
            }
            if (portalDarkGoldLocations.length() > 0){
                portalDarkGoldLocations.setLength(portalDarkGoldLocations.length() - 1);
                properties.setProperty("PortalDarkgold.location", portalDarkGoldLocations.toString());
            }
            if (tx5Locations.length() > 0){
                tx5Locations.setLength(tx5Locations.length() - 1);
                properties.setProperty("TX5.location", tx5Locations.toString());
            }
            if (trollLocations.length() > 0){
                trollLocations.setLength(trollLocations.length() - 1);
                properties.setProperty("Troll.location", trollLocations.toString());
            }
            return properties;

        } catch (ParserConfigurationException | SAXException | IOException e) {
            throw new RuntimeException(e);
        }
    }
}