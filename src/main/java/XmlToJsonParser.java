import com.fasterxml.jackson.databind.ObjectMapper;
import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class XmlToJsonParser {

    // Метод для парсинга XML и получения списка сотрудников
    public static List<Employee> parseXML(String fileName) throws Exception {
        List<Employee> employees = new ArrayList<>();

        // Создаём фабрику и построитель документа
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        DocumentBuilder builder = factory.newDocumentBuilder();

        // Парсим XML-файл
        Document document = builder.parse(new File(fileName));

        // Получаем корневой элемент <staff>
        Element root = document.getDocumentElement();

        // Получаем все дочерние узлы корневого элемента
        NodeList nodeList = root.getChildNodes();

        // Обходим узлы
        for (int i = 0; i < nodeList.getLength(); i++) {
            Node node = nodeList.item(i);

            // Нас интересуют только элементы с именем "employee"
            if (node.getNodeType() == Node.ELEMENT_NODE && node.getNodeName().equals("employee")) {
                Element employeeElement = (Element) node;

                // Извлекаем значения дочерних элементов
                long id = Long.parseLong(getElementText(employeeElement, "id"));
                String firstName = getElementText(employeeElement, "firstName");
                String lastName = getElementText(employeeElement, "lastName");
                String country = getElementText(employeeElement, "country");
                int age = Integer.parseInt(getElementText(employeeElement, "age"));

                // Создаём объект Employee и добавляем в список
                employees.add(new Employee(id, firstName, lastName, country, age));
            }
        }

        return employees;
    }

    // Вспомогательный метод для получения текста дочернего элемента по имени
    private static String getElementText(Element parent, String tagName) {
        NodeList nodeList = parent.getElementsByTagName(tagName);
        if (nodeList.getLength() > 0) {
            return nodeList.item(0).getTextContent().trim();
        }
        return "";
    }

    // Метод для преобразования списка сотрудников в JSON-строку (используем Jackson)
    public static String listToJson(List<Employee> list) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.writeValueAsString(list);
    }

    // Метод для записи строки в файл
    public static void writeString(String json, String fileName) throws Exception {
        Path path = Paths.get(fileName);
        Files.writeString(path, json);
    }

    // Главный метод для демонстрации работы
    public static void main(String[] args) {
        try {
            // 1. Парсим XML
            List<Employee> employees = parseXML("data.xml");

            // 2. Преобразуем в JSON
            String json = listToJson(employees);

            // 3. Записываем JSON в файл data2.json
            writeString(json, "data2.json");

            System.out.println("JSON успешно записан в файл data2.json");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}