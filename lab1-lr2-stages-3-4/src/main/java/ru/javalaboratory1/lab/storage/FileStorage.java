package ru.javalaboratory1.lab.storage;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXParseException;
import ru.javalaboratory1.lab.domain.BatchStatus;
import ru.javalaboratory1.lab.domain.BatchUnit;
import ru.javalaboratory1.lab.domain.Reagent;
import ru.javalaboratory1.lab.domain.ReagentBatch;
import ru.javalaboratory1.lab.domain.StockMove;
import ru.javalaboratory1.lab.domain.StockMoveType;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Чтение и запись снимка данных ({@link LabData}) в XML-файл.
 * Используется стандартный DOM из JDK — внешних зависимостей не требуется.
 *
 * Договорённость про null: необязательное поле со значением null
 * при сохранении не пишется в файл вообще (элемент отсутствует),
 * а при загрузке отсутствующий элемент читается обратно как null.
 *
 * Этот класс отвечает за уровни проверки 1 и 2 из ТЗ:
 *   1) файл существует, читается и является well-formed XML;
 *   2) у объектов есть обязательные поля и значения корректного типа.
 * Смысловые ограничения и целостность ссылок проверяет {@link FileValidator}.
 */
public class FileStorage {

    // ---------- Сохранение ----------

    public void save(LabData data, Path path) {
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document doc = builder.newDocument();

            Element root = doc.createElement("labData");
            doc.appendChild(root);

            Element reagentsEl = doc.createElement("reagents");
            root.appendChild(reagentsEl);
            for (Reagent reagent : data.getReagents()) {
                reagentsEl.appendChild(writeReagent(doc, reagent));
            }

            Element batchesEl = doc.createElement("batches");
            root.appendChild(batchesEl);
            for (ReagentBatch batch : data.getBatches()) {
                batchesEl.appendChild(writeBatch(doc, batch));
            }

            Element movesEl = doc.createElement("moves");
            root.appendChild(movesEl);
            for (StockMove move : data.getMoves()) {
                movesEl.appendChild(writeMove(doc, move));
            }

            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            transformer.transform(new DOMSource(doc), new StreamResult(path.toFile()));
        } catch (Exception e) {
            throw new FileLoadException(
                    "Ошибка сохранения: не удалось записать файл '" + path + "': " + e.getMessage());
        }
    }

    private Element writeReagent(Document doc, Reagent reagent) {
        Element el = doc.createElement("reagent");
        appendText(doc, el, "id", String.valueOf(reagent.getId()));
        appendText(doc, el, "name", reagent.getName());
        appendOptional(doc, el, "formula", reagent.getFormula());
        appendOptional(doc, el, "cas", reagent.getCas());
        appendOptional(doc, el, "hazardClass", reagent.getHazardClass());
        appendText(doc, el, "ownerUsername", reagent.getOwnerUsername());
        appendText(doc, el, "createdAt", reagent.getCreatedAt().toString());
        appendText(doc, el, "updatedAt", reagent.getUpdatedAt().toString());
        return el;
    }

    private Element writeBatch(Document doc, ReagentBatch batch) {
        Element el = doc.createElement("batch");
        appendText(doc, el, "id", String.valueOf(batch.getId()));
        appendText(doc, el, "reagentId", String.valueOf(batch.getReagentId()));
        appendText(doc, el, "label", batch.getLabel());
        appendText(doc, el, "quantityCurrent", String.valueOf(batch.getQuantityCurrent()));
        appendText(doc, el, "unit", batch.getUnit().name());
        appendText(doc, el, "location", batch.getLocation());
        appendOptional(doc, el, "expiresAt",
                batch.getExpiresAt() == null ? null : batch.getExpiresAt().toString());
        appendText(doc, el, "status", batch.getStatus().name());
        appendText(doc, el, "ownerUsername", batch.getOwnerUsername());
        appendText(doc, el, "createdAt", batch.getCreatedAt().toString());
        appendText(doc, el, "updatedAt", batch.getUpdatedAt().toString());
        return el;
    }

    private Element writeMove(Document doc, StockMove move) {
        Element el = doc.createElement("move");
        appendText(doc, el, "id", String.valueOf(move.getId()));
        appendText(doc, el, "batchId", String.valueOf(move.getBatchId()));
        appendText(doc, el, "type", move.getType().name());
        appendText(doc, el, "quantity", String.valueOf(move.getQuantity()));
        appendText(doc, el, "unit", move.getUnit().name());
        appendOptional(doc, el, "reason", move.getReason());
        appendText(doc, el, "ownerUsername", move.getOwnerUsername());
        appendText(doc, el, "movedAt", move.getMovedAt().toString());
        appendText(doc, el, "createdAt", move.getCreatedAt().toString());
        return el;
    }

    private void appendText(Document doc, Element parent, String tag, String value) {
        Element child = doc.createElement(tag);
        child.setTextContent(value);
        parent.appendChild(child);
    }

    private void appendOptional(Document doc, Element parent, String tag, String value) {
        if (value != null) {
            appendText(doc, parent, tag, value);
        }
    }

    // ---------- Загрузка ----------

    public LabData load(Path path) {
        if (!Files.exists(path)) {
            throw new FileLoadException("Ошибка загрузки: файл не найден: '" + path + "'");
        }
        if (!Files.isReadable(path)) {
            throw new FileLoadException("Ошибка загрузки: файл недоступен для чтения: '" + path + "'");
        }

        Document doc;
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            // Парсер по умолчанию печатает ошибки в stderr — заглушаем его.
            // Фатальные ошибки всё равно прилетят исключением и будут обработаны ниже.
            builder.setErrorHandler(new QuietErrorHandler());
            doc = builder.parse(path.toFile());
        } catch (ParserConfigurationException e) {
            throw new FileLoadException(
                    "Ошибка загрузки: не удалось настроить XML-парсер: " + e.getMessage());
        } catch (IOException e) {
            throw new FileLoadException(
                    "Ошибка загрузки: не удалось прочитать файл '" + path + "': " + e.getMessage());
        } catch (Exception e) {
            throw new FileLoadException(
                    "Ошибка загрузки: файл '" + path + "' не является корректным XML: " + e.getMessage());
        }

        Element root = doc.getDocumentElement();
        if (root == null || !"labData".equals(root.getNodeName())) {
            throw new FileLoadException(
                    "Ошибка загрузки: корневой элемент файла должен называться <labData>");
        }

        LabData data = new LabData();
        data.setReagents(readReagents(requireSection(root, "reagents")));
        data.setBatches(readBatches(requireSection(root, "batches")));
        data.setMoves(readMoves(requireSection(root, "moves")));
        return data;
    }

    private Element requireSection(Element root, String tag) {
        Element section = firstChild(root, tag);
        if (section == null) {
            throw new FileLoadException(
                    "Ошибка загрузки: в файле отсутствует обязательная секция <" + tag + ">");
        }
        return section;
    }

    private List<Reagent> readReagents(Element section) {
        List<Reagent> result = new ArrayList<>();
        for (Element el : childElements(section, "reagent")) {
            long id = requireLong(el, "id", "реактива");
            String where = "реактив id=" + id;
            Reagent reagent = new Reagent();
            reagent.setId(id);
            reagent.setName(requireText(el, "name", where));
            reagent.setFormula(optionalText(el, "formula"));
            reagent.setCas(optionalText(el, "cas"));
            reagent.setHazardClass(optionalText(el, "hazardClass"));
            reagent.setOwnerUsername(requireText(el, "ownerUsername", where));
            reagent.setCreatedAt(requireInstant(el, "createdAt", where));
            reagent.setUpdatedAt(requireInstant(el, "updatedAt", where));
            result.add(reagent);
        }
        return result;
    }

    private List<ReagentBatch> readBatches(Element section) {
        List<ReagentBatch> result = new ArrayList<>();
        for (Element el : childElements(section, "batch")) {
            long id = requireLong(el, "id", "партии");
            String where = "партия id=" + id;
            ReagentBatch batch = new ReagentBatch();
            batch.setId(id);
            batch.setReagentId(requireLong(el, "reagentId", where));
            batch.setLabel(requireText(el, "label", where));
            batch.setQuantityCurrent(requireDouble(el, "quantityCurrent", where));
            batch.setUnit(requireEnum(el, "unit", where, BatchUnit.class));
            batch.setLocation(requireText(el, "location", where));
            String expires = optionalText(el, "expiresAt");
            batch.setExpiresAt(expires == null ? null : parseInstant(expires, "expiresAt", where));
            batch.setStatus(requireEnum(el, "status", where, BatchStatus.class));
            batch.setOwnerUsername(requireText(el, "ownerUsername", where));
            batch.setCreatedAt(requireInstant(el, "createdAt", where));
            batch.setUpdatedAt(requireInstant(el, "updatedAt", where));
            result.add(batch);
        }
        return result;
    }

    private List<StockMove> readMoves(Element section) {
        List<StockMove> result = new ArrayList<>();
        for (Element el : childElements(section, "move")) {
            long id = requireLong(el, "id", "движения");
            String where = "движение id=" + id;
            StockMove move = new StockMove();
            move.setId(id);
            move.setBatchId(requireLong(el, "batchId", where));
            move.setType(requireEnum(el, "type", where, StockMoveType.class));
            move.setQuantity(requireDouble(el, "quantity", where));
            move.setUnit(requireEnum(el, "unit", where, BatchUnit.class));
            move.setReason(optionalText(el, "reason"));
            move.setOwnerUsername(requireText(el, "ownerUsername", where));
            move.setMovedAt(requireInstant(el, "movedAt", where));
            move.setCreatedAt(requireInstant(el, "createdAt", where));
            result.add(move);
        }
        return result;
    }

    // ---------- Вспомогательные методы чтения ----------

    private List<Element> childElements(Element parent, String tag) {
        List<Element> result = new ArrayList<>();
        NodeList nodes = parent.getChildNodes();
        for (int i = 0; i < nodes.getLength(); i++) {
            Node node = nodes.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE && tag.equals(node.getNodeName())) {
                result.add((Element) node);
            }
        }
        return result;
    }

    private Element firstChild(Element parent, String tag) {
        List<Element> children = childElements(parent, tag);
        return children.isEmpty() ? null : children.get(0);
    }

    private String optionalText(Element parent, String tag) {
        Element child = firstChild(parent, tag);
        if (child == null) {
            return null;
        }
        String text = child.getTextContent().trim();
        return text.isEmpty() ? null : text;
    }

    private String requireText(Element parent, String tag, String where) {
        String text = optionalText(parent, tag);
        if (text == null) {
            throw new FileLoadException(
                    "Ошибка загрузки: у объекта (" + where + ") отсутствует обязательное поле <" + tag + ">");
        }
        return text;
    }

    private long requireLong(Element parent, String tag, String where) {
        String text = optionalText(parent, tag);
        if (text == null) {
            throw new FileLoadException(
                    "Ошибка загрузки: у объекта (" + where + ") отсутствует обязательное поле <" + tag + ">");
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            throw new FileLoadException("Ошибка загрузки: поле <" + tag + "> у объекта (" + where
                    + ") не является целым числом: '" + text + "'");
        }
    }

    private double requireDouble(Element parent, String tag, String where) {
        String text = requireText(parent, tag, where);
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new FileLoadException("Ошибка загрузки: поле <" + tag + "> у объекта (" + where
                    + ") не является числом: '" + text + "'");
        }
    }

    private <E extends Enum<E>> E requireEnum(Element parent, String tag, String where, Class<E> type) {
        String text = requireText(parent, tag, where);
        try {
            return Enum.valueOf(type, text);
        } catch (IllegalArgumentException e) {
            throw new FileLoadException("Ошибка загрузки: поле <" + tag + "> у объекта (" + where
                    + ") имеет недопустимое значение '" + text + "'. Допустимые: "
                    + allowedValues(type));
        }
    }

    private Instant requireInstant(Element parent, String tag, String where) {
        return parseInstant(requireText(parent, tag, where), tag, where);
    }

    private Instant parseInstant(String text, String tag, String where) {
        try {
            return Instant.parse(text);
        } catch (DateTimeParseException e) {
            throw new FileLoadException("Ошибка загрузки: поле <" + tag + "> у объекта (" + where
                    + ") не является датой в формате ISO-8601: '" + text + "'");
        }
    }

    private <E extends Enum<E>> String allowedValues(Class<E> type) {
        StringBuilder sb = new StringBuilder();
        for (E constant : type.getEnumConstants()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(constant.name());
        }
        return sb.toString();
    }

    /**
     * Тихий обработчик ошибок XML-парсера: ничего не печатает в консоль.
     * Фатальные ошибки повторно бросаются — их перехватывает {@link #load(Path)}
     * и превращает в понятное сообщение {@link FileLoadException}.
     */
    private static class QuietErrorHandler implements ErrorHandler {
        @Override
        public void warning(SAXParseException e) {
            // предупреждения игнорируем
        }

        @Override
        public void error(SAXParseException e) throws SAXParseException {
            throw e;
        }

        @Override
        public void fatalError(SAXParseException e) throws SAXParseException {
            throw e;
        }
    }
}
