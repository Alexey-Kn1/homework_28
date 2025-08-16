import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.opencsv.CSVReader;
import com.opencsv.bean.ColumnPositionMappingStrategy;
import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.*;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        // Задание 1:

        String[] columnMapping = {"id", "firstName", "lastName", "country", "age"};

        List<Employee> list = parseCSV(columnMapping, "data.csv");

        String serialized = listToJson(list);

        WriteString(serialized, "data.json");

        // Задание 2:

        list = parseXml("data2.xml");

        serialized = listToJson(list);

        WriteString(serialized, "data2.json");

        // Задание 3:

        String fileContent = readString("data.json");

        list = jsonToList(fileContent);

        for (Employee element : list) {
            System.out.println(element);
        }
    }

    private static List<Employee> parseCSV(String[] columnMapping, String fileName) throws IOException {
         try (FileReader f = new FileReader(fileName)) {
             ColumnPositionMappingStrategy<Employee> strategy = new ColumnPositionMappingStrategy<Employee>();

            strategy.setType(Employee.class);

            strategy.setColumnMapping(columnMapping);

             CsvToBean<Employee> toBean = new CsvToBeanBuilder<Employee>(new CSVReader(f))
                    .withMappingStrategy(strategy)
                    .build();

            return toBean.parse();
        }
    }

    private static String listToJson(List<Employee> list) {
        Type listType = new TypeToken<List<Employee>>(){}.getType();

        Gson gson = new GsonBuilder()
                .setPrettyPrinting() // Почему бы не вывести красиво...
                .create();

        return gson.toJson(list, listType);
    }

    private static void WriteString(String str, String filePath) throws IOException {
        try (FileWriter writer = new FileWriter(filePath)) {
            writer.write(str);
        }
    }

    private static List<Employee> parseXml(String filePath) throws ParserConfigurationException, SAXException, IOException {
        ArrayList<Employee> resList = new ArrayList<Employee>();

        Document doc = DocumentBuilderFactory
                .newInstance()
                .newDocumentBuilder()
                .parse(new File(filePath));

        Element root = doc.getDocumentElement();

        NodeList employeesNodes = root.getChildNodes();

        int nodesCount = employeesNodes.getLength();

        for (int i = 0; i < nodesCount; i++) {
            Node employeeNode = employeesNodes.item(i);

            if (employeeNode.getNodeType() == Node.ELEMENT_NODE) {
                Element employeeNodeAsElement = (Element)employeeNode;

                long id          = Long.parseLong(employeeNodeAsElement.getElementsByTagName("id").item(0).getTextContent());
                String firstName = employeeNodeAsElement.getElementsByTagName("firstName").item(0).getTextContent();
                String lastName  = employeeNodeAsElement.getElementsByTagName("lastName").item(0).getTextContent();
                String country   = employeeNodeAsElement.getElementsByTagName("country").item(0).getTextContent();
                int age          = Integer.parseInt(employeeNodeAsElement.getElementsByTagName("age").item(0).getTextContent());

                resList.add(new Employee(id, firstName, lastName, country, age));
            }
        }

        return resList;
    }

    private static String readString(String filePath) throws IOException {
        StringBuilder res = new StringBuilder();

        try (BufferedReader r = new BufferedReader(new FileReader(filePath))) {
            for (int ch = r.read(); ch != -1; ch = r.read()) {
                res.append((char) ch);
            }
        }

        return res.toString();
    }

    private static List<Employee> jsonToList(String json) {
        List<Employee> res = new ArrayList<>();

        Gson gson = new GsonBuilder()
                .create();

        JsonParser parser = new JsonParser();

        JsonArray array = (JsonArray)parser.parse(json);

        for (JsonElement element : array) {
            res.add((Employee) gson.fromJson(element, Employee.class));
        }

        return res;
    }
}
