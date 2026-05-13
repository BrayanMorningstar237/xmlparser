import java.util.Stack;

public class XmlParser {
    public static void parse(String xml, StringBuilder log) throws Exception {
        Stack<String> tagStack = new Stack<>();
        int i = 0;
        int length = xml.length();

        while (i < length) {
            if (xml.charAt(i) == '<') {
                if (i + 1 < length && xml.charAt(i + 1) == '?') {
                    int closeDecl = xml.indexOf("?>", i);
                    if (closeDecl == -1) throw new Exception("Malformed XML Declaration blueprint header.");
                    i = closeDecl + 2;
                    continue;
                }

                int closingBracket = xml.indexOf('>', i);
                if (closingBracket == -1) {
                    throw new Exception("Malformed tag structure layout. Missing closing '>' near index: " + i);
                }

                String tagContent = xml.substring(i + 1, closingBracket).trim();

                if (tagContent.startsWith("/")) {
                    String tagName = tagContent.substring(1);
                    if (tagStack.isEmpty()) {
                        throw new Exception("Unexpected closing element tag identifier target: &lt;/" + tagName + "&gt;");
                    }
                    String lastOpenedTag = tagStack.pop();
                    if (!lastOpenedTag.equals(tagName)) {
                        throw new Exception("Mismatched elements: Expected &lt;/" + lastOpenedTag + "&gt;, but detected &lt;/" + tagName + "&gt;");
                    }
                    log.append("<span class='token-close'>Closed Element: [").append(tagName).append("]</span><br>");
                } else if (tagContent.endsWith("/")) {
                    String tagName = tagContent.substring(0, tagContent.length() - 1).trim();
                    log.append("<span class='token-self'>Detected Self-Closing XML element: [").append(tagName).append("]</span><br>");
                } else {
                    String tagName = tagContent.split("\\s+")[0];
                    tagStack.push(tagName);
                    log.append("<span class='token-open'>Opened Element: [").append(tagName).append("]</span><br>");
                }
                i = closingBracket + 1;
            } else {
                int nextOpeningBracket = xml.indexOf('<', i);
                if (nextOpeningBracket == -1) break;

                String content = xml.substring(i, nextOpeningBracket).trim();
                if (!content.isEmpty() && !tagStack.isEmpty()) {
                    log.append("<span class='token-value'>&nbsp;&nbsp;&rArr; Value nested inside &lt;").append(tagStack.peek()).append("&gt;: \"<b>").append(content).append("</b>\"</span><br>");
                }
                i = nextOpeningBracket;
            }
        }

        if (!tagStack.isEmpty()) {
            throw new Exception("Incomplete constraints. Unclosed open tree node layers remaining: " + tagStack);
        }
    }
}
