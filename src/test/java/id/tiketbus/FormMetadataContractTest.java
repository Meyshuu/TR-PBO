package id.tiketbus;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class FormMetadataContractTest {
    private static final List<String> REQUIRED_COMPONENTS = List.of(
            "memberName", "memberPhone", "memberTrips", "memberBookings",
            "memberLoginButton", "memberSaveButton", "memberLogoutButton",
            "bookButton", "rescheduleButton", "cancelButton", "refreshTripsButton",
            "busName", "origin", "destination", "departure", "price", "capacity",
            "tripsTable", "adminBookings", "createTripButton", "updateTripButton",
            "deleteTripButton", "clearTripButton", "refreshAdminButton",
            "addAdminButton", "deleteAdminButton", "logoutAdminButton",
            "mainTabs", "adminDataTabs", "memberTopPanel", "memberProfilePanel",
            "memberBookingActionsPanel", "memberHelpLabel", "adminHeaderPanel",
            "adminFormPanel", "adminActionsPanel", "adminHelpLabel");

    private FormMetadataContractTest() { }

    public static void main(String[] args) throws Exception {
        Path root = args.length == 0 ? Path.of(".") : Path.of(args[0]);
        Path formPath = root.resolve("src/main/java/id/tiketbus/TiketBusFrame.form");
        Path sourcePath = root.resolve("src/main/java/id/tiketbus/TiketBusFrame.java");

        require(Files.isRegularFile(formPath), "TiketBusFrame.form is missing");
        require(Files.isRegularFile(sourcePath), "TiketBusFrame.java is missing");

        var document = DocumentBuilderFactory.newInstance()
                .newDocumentBuilder()
                .parse(formPath.toFile());
        Set<String> formNames = new HashSet<>();
        NodeList elements = document.getElementsByTagName("*");
        for (int i = 0; i < elements.getLength(); i++) {
            Node node = elements.item(i);
            if (node instanceof Element element && element.hasAttribute("name")) {
                formNames.add(element.getAttribute("name"));
            }
        }

        String source = Files.readString(sourcePath);
        for (String name : REQUIRED_COMPONENTS) {
            require(formNames.contains(name), "Form metadata is missing component: " + name);
            require(source.contains(name), "Java form source is missing component: " + name);
        }

        assertSingleLogoutButton(document);
        require(!source.contains("memberLogoutButton1"),
                "Java form source contains a duplicate member logout button");

        assertTextFieldColumns(document, source, "memberName", "18");
        assertTextFieldColumns(document, source, "memberPhone", "16");
        assertTextFieldColumns(document, source, "busName", "16");
        assertTextFieldColumns(document, source, "origin", "12");
        assertTextFieldColumns(document, source, "destination", "12");
        assertTextFieldColumns(document, source, "departure", "20");
        assertTextFieldColumns(document, source, "price", "14");

        assertLayout(document, "mainTabs",
                "org.netbeans.modules.form.compat2.layouts.support.JTabbedPaneSupportLayout");
        assertLayout(document, "adminDataTabs",
                "org.netbeans.modules.form.compat2.layouts.support.JTabbedPaneSupportLayout");
        assertLayout(document, "memberPanel", "org.netbeans.modules.form.compat2.layouts.DesignBorderLayout");
        assertLayoutChild(document, "memberPanel", "memberTopPanel", "North");
        assertLayoutChild(document, "memberPanel", "memberBookingsScrollPane", "Center");
        assertLayoutChild(document, "memberPanel", "memberHelpLabel", "South");
        assertLayout(document, "memberTopPanel", "org.netbeans.modules.form.compat2.layouts.DesignGridLayout");
        assertLayoutProperty(document, "memberTopPanel", "rows", "2");
        assertLayoutProperty(document, "memberTopPanel", "columns", "1");
        assertDirectChildren(document, "memberTopPanel", "memberProfilePanel", "memberBookingActionsPanel");
        assertLayout(document, "memberProfilePanel", "org.netbeans.modules.form.compat2.layouts.DesignFlowLayout");
        assertLayout(document, "memberBookingActionsPanel", "org.netbeans.modules.form.compat2.layouts.DesignFlowLayout");

        assertLayout(document, "adminPanel", "org.netbeans.modules.form.compat2.layouts.DesignBorderLayout");
        assertLayoutChild(document, "adminPanel", "adminHeaderPanel", "North");
        assertLayoutChild(document, "adminPanel", "adminDataTabs", "Center");
        assertLayoutChild(document, "adminPanel", "adminHelpLabel", "South");
        assertLayout(document, "adminHeaderPanel", "org.netbeans.modules.form.compat2.layouts.DesignBorderLayout");
        assertDirectChildren(document, "adminHeaderPanel", "adminFormPanel", "adminActionsPanel");
        assertLayout(document, "adminFormPanel", "org.netbeans.modules.form.compat2.layouts.DesignFlowLayout");
        assertLayout(document, "adminActionsPanel", "org.netbeans.modules.form.compat2.layouts.DesignFlowLayout");

        assertTabTitle(document, "mainTabs", "memberPanel", "Member - Pemesanan");
        assertTabTitle(document, "mainTabs", "adminPanel", "Admin - Kelola Bus");
        assertTabTitle(document, "adminDataTabs", "tripsScrollPane", "Daftar Perjalanan");
        assertTabTitle(document, "adminDataTabs", "adminBookingsScrollPane", "Rekap Pemesanan Member");
        require(source.contains("addTab(\"Member - Pemesanan\", memberPanel)"),
                "Java source is missing the member tab title");
        require(source.contains("addTab(\"Admin - Kelola Bus\", adminPanel)"),
                "Java source is missing the admin tab title");
        require(source.contains("addTab(\"Daftar Perjalanan\", tripsScrollPane)"),
                "Java source is missing the trip-list tab title");
        require(source.contains("addTab(\"Rekap Pemesanan Member\", adminBookingsScrollPane)"),
                "Java source is missing the booking-recap tab title");

        System.out.println("Form metadata contract passed for " + REQUIRED_COMPONENTS.size() + " components.");
    }

    private static void assertTextFieldColumns(Document document, String source,
            String componentName, String expectedColumns) {
        Element properties = directChild(namedElement(document, componentName), "Properties");
        Element columns = namedChild(properties, "Property", "columns");
        require(columns != null && expectedColumns.equals(columns.getAttribute("value")),
                componentName + " must have " + expectedColumns + " columns in form metadata");
        require(source.contains(componentName + ".setColumns(" + expectedColumns + ");"),
                componentName + " must have " + expectedColumns + " columns in Java source");
    }

    private static void assertSingleLogoutButton(Document document) {
        Element subcomponents = directChild(namedElement(document, "memberProfilePanel"), "SubComponents");
        NodeList children = subcomponents.getChildNodes();
        int logoutButtons = 0;
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node instanceof Element component
                    && "Component".equals(component.getTagName())
                    && "javax.swing.JButton".equals(component.getAttribute("class"))) {
                Element properties = directChild(component, "Properties");
                Element text = namedChild(properties, "Property", "text");
                if (text != null && "Logout Member".equals(text.getAttribute("value"))) {
                    logoutButtons++;
                }
            }
        }
        require(logoutButtons == 1, "Member profile must contain exactly one logout button");
    }

    private static void assertLayout(Document document, String componentName, String expectedClass) {
        Element component = namedElement(document, componentName);
        Element layout = directChild(component, "Layout");
        require(layout != null && expectedClass.equals(layout.getAttribute("class")),
                componentName + " must use layout " + expectedClass);
    }

    private static void assertLayoutProperty(Document document, String componentName,
            String propertyName, String expectedValue) {
        Element layout = directChild(namedElement(document, componentName), "Layout");
        Element property = namedChild(layout, "Property", propertyName);
        require(property != null && expectedValue.equals(property.getAttribute("value")),
                componentName + " must set " + propertyName + " to " + expectedValue);
    }

    private static void assertLayoutChild(Document document, String parentName,
            String childName, String direction) {
        Element parent = namedElement(document, parentName);
        Element subcomponents = directChild(parent, "SubComponents");
        Element child = namedChild(subcomponents, null, childName);
        require(child != null, parentName + " is missing child " + childName);
        Element constraints = directChild(child, "Constraints");
        Element constraint = constraints == null ? null : directChild(constraints, "Constraint");
        Element position = constraint == null ? null : directChild(constraint, "BorderConstraints");
        require(constraint != null
                        && "org.netbeans.modules.form.compat2.layouts.DesignBorderLayout"
                                .equals(constraint.getAttribute("layoutClass"))
                        && "org.netbeans.modules.form.compat2.layouts.DesignBorderLayout$BorderConstraintsDescription"
                                .equals(constraint.getAttribute("value"))
                        && position != null && direction.equals(position.getAttribute("direction")),
                childName + " must be placed in BorderLayout " + direction);
    }

    private static void assertDirectChildren(Document document, String parentName, String... names) {
        Element subcomponents = directChild(namedElement(document, parentName), "SubComponents");
        for (String name : names) {
            require(namedChild(subcomponents, null, name) != null,
                    parentName + " is missing child " + name);
        }
    }

    private static void assertTabTitle(Document document, String parentName,
            String childName, String title) {
        Element parent = namedElement(document, parentName);
        Element child = namedChild(directChild(parent, "SubComponents"), null, childName);
        Element constraints = child == null ? null : directChild(child, "Constraints");
        Element constraint = constraints == null ? null : directChild(constraints, "Constraint");
        require(constraint != null
                        && "org.netbeans.modules.form.compat2.layouts.support.JTabbedPaneSupportLayout"
                                .equals(constraint.getAttribute("layoutClass"))
                        && "org.netbeans.modules.form.compat2.layouts.support.JTabbedPaneSupportLayout$JTabbedPaneConstraintsDescription"
                                .equals(constraint.getAttribute("value")),
                childName + " must use NetBeans JTabbedPane constraints");
        Element tabConstraints = directChild(constraint, "JTabbedPaneConstraints");
        Element titleProperty = namedChild(tabConstraints, "Property", "tabTitle");
        require(tabConstraints != null && title.equals(tabConstraints.getAttribute("tabName"))
                        && titleProperty != null && title.equals(titleProperty.getAttribute("value")),
                "Form metadata is missing NetBeans tab title: " + title);
    }

    private static Element namedElement(Document document, String name) {
        NodeList elements = document.getElementsByTagName("*");
        for (int i = 0; i < elements.getLength(); i++) {
            Node node = elements.item(i);
            if (node instanceof Element element && name.equals(element.getAttribute("name"))) {
                return element;
            }
        }
        return null;
    }

    private static Element namedChild(Element parent, String tagName, String name) {
        if (parent == null) {
            return null;
        }
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node instanceof Element element
                    && (tagName == null || tagName.equals(element.getTagName()))
                    && name.equals(element.getAttribute("name"))) {
                return element;
            }
        }
        return null;
    }

    private static Element directChild(Element parent, String tagName) {
        if (parent == null) {
            return null;
        }
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node instanceof Element element && tagName.equals(element.getTagName())) {
                return element;
            }
        }
        return null;
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
