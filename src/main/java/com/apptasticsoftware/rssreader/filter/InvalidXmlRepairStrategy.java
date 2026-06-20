package com.apptasticsoftware.rssreader.filter;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * A {@link FeedFilter} implementation that repairs common XML entity encoding errors
 * and removes invalid XML characters from the feed stream.
 * <p>
 * This strategy builds upon {@link InvalidXmlCharacterFilter} by adding automatic
 * repair capabilities for frequently encountered XML entity encoding issues,
 * improving compatibility with poorly formatted feeds.
 * </p>
 *
 * <p><strong>Repair capabilities:</strong></p>
 * <ul>
 *   <li>Unescaped ampersands (&amp;) in text content</li>
 *   <li>Unclosed entities (missing semicolon)</li>
 *   <li>Invalid numeric character references</li>
 *   <li>Undefined named entities (HTML entities)</li>
 *   <li>Double-encoded entities</li>
 *   <li>Invalid XML character filtering</li>
 * </ul>
 */
public class InvalidXmlRepairStrategy implements FeedFilter {

    private final boolean repairUnescapedAmpersand;
    private final boolean repairUnclosedEntity;
    private final boolean repairInvalidNumericEntity;
    private final boolean repairUndefinedNamedEntity;
    private final boolean repairDoubleEncodedEntity;

    /**
     * Constructs a new {@code InvalidXmlRepairStrategy} with all repair options enabled.
     */
    public InvalidXmlRepairStrategy() {
        this(true, true, true, true, true);
    }

    /**
     * Constructs a new {@code InvalidXmlRepairStrategy} with specified repair options.
     *
     * @param repairUnescapedAmpersand     whether to repair unescaped ampersands
     * @param repairUnclosedEntity         whether to repair unclosed entities (missing semicolon)
     * @param repairInvalidNumericEntity   whether to repair invalid numeric character references
     * @param repairUndefinedNamedEntity   whether to repair undefined named entities
     * @param repairDoubleEncodedEntity    whether to repair double-encoded entities
     */
    public InvalidXmlRepairStrategy(boolean repairUnescapedAmpersand,
                                    boolean repairUnclosedEntity,
                                    boolean repairInvalidNumericEntity,
                                    boolean repairUndefinedNamedEntity,
                                    boolean repairDoubleEncodedEntity) {
        this.repairUnescapedAmpersand = repairUnescapedAmpersand;
        this.repairUnclosedEntity = repairUnclosedEntity;
        this.repairInvalidNumericEntity = repairInvalidNumericEntity;
        this.repairUndefinedNamedEntity = repairUndefinedNamedEntity;
        this.repairDoubleEncodedEntity = repairDoubleEncodedEntity;
    }

    @Override
    public InputStream filter(InputStream feedStream) {
        return new StreamingXmlRepairInputStream(feedStream, StandardCharsets.UTF_8,
                repairUnescapedAmpersand, repairUnclosedEntity,
                repairInvalidNumericEntity, repairUndefinedNamedEntity,
                repairDoubleEncodedEntity);
    }

    private static class StreamingXmlRepairInputStream extends InputStream {
        private static final String CDATA_START = "<![CDATA[";
        private static final String CDATA_END = "]]>";
        private static final int MAX_ENTITY_LENGTH = 32;

        private static final Set<String> XML_PREDEFINED_ENTITIES;
        private static final Map<String, String> HTML_ENTITY_REPLACEMENTS;

        static {
            XML_PREDEFINED_ENTITIES = new HashSet<>();
            XML_PREDEFINED_ENTITIES.add("amp");
            XML_PREDEFINED_ENTITIES.add("lt");
            XML_PREDEFINED_ENTITIES.add("gt");
            XML_PREDEFINED_ENTITIES.add("apos");
            XML_PREDEFINED_ENTITIES.add("quot");

            HTML_ENTITY_REPLACEMENTS = new HashMap<>();
            HTML_ENTITY_REPLACEMENTS.put("nbsp", "&#160;");
            HTML_ENTITY_REPLACEMENTS.put("copy", "&#169;");
            HTML_ENTITY_REPLACEMENTS.put("reg", "&#174;");
            HTML_ENTITY_REPLACEMENTS.put("trade", "&#8482;");
            HTML_ENTITY_REPLACEMENTS.put("hellip", "&#8230;");
            HTML_ENTITY_REPLACEMENTS.put("mdash", "&#8212;");
            HTML_ENTITY_REPLACEMENTS.put("ndash", "&#8211;");
            HTML_ENTITY_REPLACEMENTS.put("ldquo", "&#8220;");
            HTML_ENTITY_REPLACEMENTS.put("rdquo", "&#8221;");
            HTML_ENTITY_REPLACEMENTS.put("lsquo", "&#8216;");
            HTML_ENTITY_REPLACEMENTS.put("rsquo", "&#8217;");
            HTML_ENTITY_REPLACEMENTS.put("laquo", "&#171;");
            HTML_ENTITY_REPLACEMENTS.put("raquo", "&#187;");
            HTML_ENTITY_REPLACEMENTS.put("auml", "&#228;");
            HTML_ENTITY_REPLACEMENTS.put("ouml", "&#246;");
            HTML_ENTITY_REPLACEMENTS.put("uuml", "&#252;");
            HTML_ENTITY_REPLACEMENTS.put("Auml", "&#196;");
            HTML_ENTITY_REPLACEMENTS.put("Ouml", "&#214;");
            HTML_ENTITY_REPLACEMENTS.put("Uuml", "&#220;");
            HTML_ENTITY_REPLACEMENTS.put("aacute", "&#225;");
            HTML_ENTITY_REPLACEMENTS.put("eacute", "&#233;");
            HTML_ENTITY_REPLACEMENTS.put("iacute", "&#237;");
            HTML_ENTITY_REPLACEMENTS.put("oacute", "&#243;");
            HTML_ENTITY_REPLACEMENTS.put("uacute", "&#250;");
            HTML_ENTITY_REPLACEMENTS.put("agrave", "&#224;");
            HTML_ENTITY_REPLACEMENTS.put("egrave", "&#232;");
            HTML_ENTITY_REPLACEMENTS.put("igrave", "&#236;");
            HTML_ENTITY_REPLACEMENTS.put("ograve", "&#242;");
            HTML_ENTITY_REPLACEMENTS.put("ugrave", "&#249;");
            HTML_ENTITY_REPLACEMENTS.put("acirc", "&#226;");
            HTML_ENTITY_REPLACEMENTS.put("ecirc", "&#234;");
            HTML_ENTITY_REPLACEMENTS.put("icirc", "&#238;");
            HTML_ENTITY_REPLACEMENTS.put("ocirc", "&#244;");
            HTML_ENTITY_REPLACEMENTS.put("ucirc", "&#251;");
            HTML_ENTITY_REPLACEMENTS.put("atilde", "&#227;");
            HTML_ENTITY_REPLACEMENTS.put("otilde", "&#245;");
            HTML_ENTITY_REPLACEMENTS.put("ntilde", "&#241;");
            HTML_ENTITY_REPLACEMENTS.put("ccedil", "&#231;");
            HTML_ENTITY_REPLACEMENTS.put("Ccedil", "&#199;");
            HTML_ENTITY_REPLACEMENTS.put("szlig", "&#223;");
            HTML_ENTITY_REPLACEMENTS.put("aring", "&#229;");
            HTML_ENTITY_REPLACEMENTS.put("Aring", "&#197;");
            HTML_ENTITY_REPLACEMENTS.put("oslash", "&#248;");
            HTML_ENTITY_REPLACEMENTS.put("Oslash", "&#216;");
            HTML_ENTITY_REPLACEMENTS.put("aelig", "&#230;");
            HTML_ENTITY_REPLACEMENTS.put("AElig", "&#198;");
            HTML_ENTITY_REPLACEMENTS.put("micro", "&#181;");
            HTML_ENTITY_REPLACEMENTS.put("deg", "&#176;");
            HTML_ENTITY_REPLACEMENTS.put("plusmn", "&#177;");
            HTML_ENTITY_REPLACEMENTS.put("pound", "&#163;");
            HTML_ENTITY_REPLACEMENTS.put("euro", "&#8364;");
            HTML_ENTITY_REPLACEMENTS.put("yen", "&#165;");
            HTML_ENTITY_REPLACEMENTS.put("cent", "&#162;");
            HTML_ENTITY_REPLACEMENTS.put("sect", "&#167;");
            HTML_ENTITY_REPLACEMENTS.put("para", "&#182;");
            HTML_ENTITY_REPLACEMENTS.put("middot", "&#183;");
            HTML_ENTITY_REPLACEMENTS.put("frac12", "&#189;");
            HTML_ENTITY_REPLACEMENTS.put("frac14", "&#188;");
            HTML_ENTITY_REPLACEMENTS.put("frac34", "&#190;");
            HTML_ENTITY_REPLACEMENTS.put("sup2", "&#178;");
            HTML_ENTITY_REPLACEMENTS.put("sup3", "&#179;");
            HTML_ENTITY_REPLACEMENTS.put("sup1", "&#185;");
            HTML_ENTITY_REPLACEMENTS.put("quot", "&quot;");
            HTML_ENTITY_REPLACEMENTS.put("amp", "&amp;");
            HTML_ENTITY_REPLACEMENTS.put("lt", "&lt;");
            HTML_ENTITY_REPLACEMENTS.put("gt", "&gt;");
            HTML_ENTITY_REPLACEMENTS.put("apos", "&apos;");
        }

        private final Reader reader;
        private final Charset charset;
        private final boolean repairUnescapedAmpersand;
        private final boolean repairUnclosedEntity;
        private final boolean repairInvalidNumericEntity;
        private final boolean repairUndefinedNamedEntity;
        private final boolean repairDoubleEncodedEntity;
        private final ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream(1024);
        private byte[] buffer = new byte[0];
        private int bufferPos = 0;

        private final StringBuilder entityBuffer = new StringBuilder();
        private final StringBuilder cdataBuffer = new StringBuilder();
        private boolean inEntity = false;
        private boolean inCDATA = false;
        private int cdataMatchPos = 0;
        private int cdataEndMatchPos = 0;
        private boolean inTag = false;
        private boolean inAttributeValue = false;
        private char attributeQuoteChar = '\0';
        private char previousChar = '\0';
        private boolean attributeStartedWithCurlyQuote = false;

        public StreamingXmlRepairInputStream(InputStream inputStream, Charset charset,
                                            boolean repairUnescapedAmpersand,
                                            boolean repairUnclosedEntity,
                                            boolean repairInvalidNumericEntity,
                                            boolean repairUndefinedNamedEntity,
                                            boolean repairDoubleEncodedEntity) {
            this.reader = new InputStreamReader(inputStream, charset);
            this.charset = charset;
            this.repairUnescapedAmpersand = repairUnescapedAmpersand;
            this.repairUnclosedEntity = repairUnclosedEntity;
            this.repairInvalidNumericEntity = repairInvalidNumericEntity;
            this.repairUndefinedNamedEntity = repairUndefinedNamedEntity;
            this.repairDoubleEncodedEntity = repairDoubleEncodedEntity;
        }

        @Override
        public int read() throws IOException {
            if (bufferPos >= buffer.length) {
                refillBuffer();
                if (buffer.length == 0) {
                    return -1;
                }
            }
            return buffer[bufferPos++] & 0xFF;
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            int bytesRead = 0;
            while (len > 0) {
                if (bufferPos >= buffer.length) {
                    refillBuffer();
                    if (buffer.length == 0) {
                        return bytesRead == 0 ? -1 : bytesRead;
                    }
                }
                int toCopy = Math.min(len, buffer.length - bufferPos);
                System.arraycopy(buffer, bufferPos, b, off, toCopy);
                bufferPos += toCopy;
                off += toCopy;
                len -= toCopy;
                bytesRead += toCopy;
            }
            return bytesRead;
        }

        @SuppressWarnings({"java:S135", "java:S3776"})
        private void refillBuffer() throws IOException {
            byteBuffer.reset();

            while (true) {
                int c = reader.read();
                if (c == -1) {
                    handleEof();
                    break;
                }

                char ch = (char) c;

                if (!isValidXmlChar(ch)) {
                    continue;
                }

                if (!inCDATA && ch == CDATA_START.charAt(cdataMatchPos)) {
                    cdataMatchPos++;
                    cdataBuffer.append(ch);
                    if (cdataMatchPos == CDATA_START.length()) {
                        inCDATA = true;
                        cdataMatchPos = 0;
                        writeStringToBuffer(cdataBuffer.toString());
                        cdataBuffer.setLength(0);
                    }
                    continue;
                } else if (!inCDATA && cdataMatchPos > 0) {
                    String buffered = cdataBuffer.toString();
                    cdataBuffer.setLength(0);
                    cdataMatchPos = 0;
                    for (int i = 0; i < buffered.length(); i++) {
                        processRegularChar(buffered.charAt(i));
                    }
                    processRegularChar(ch);
                } else if (inCDATA) {
                    processCdataChar(ch);
                } else {
                    processRegularChar(ch);
                }

                if (byteBuffer.size() > 0) {
                    break;
                }
            }

            buffer = byteBuffer.toByteArray();
            bufferPos = 0;
        }

        private void handleEof() throws IOException {
            if (inEntity && !inCDATA) {
                handleIncompleteEntity();
            }
            if (cdataBuffer.length() > 0) {
                writeStringToBuffer(cdataBuffer.toString());
            }
        }

        private void handleIncompleteEntity() throws IOException {
            String entity = entityBuffer.toString();
            if (repairUnclosedEntity && entity.length() > 1) {
                String repaired = repairUnclosedEntity(entity);
                writeStringToBuffer(repaired);
            } else {
                writeStringToBuffer(entity);
            }
            entityBuffer.setLength(0);
            inEntity = false;
        }

        private void processCdataChar(char ch) throws IOException {
            if (ch == CDATA_END.charAt(cdataEndMatchPos)) {
                cdataEndMatchPos++;
                cdataBuffer.append(ch);
                if (cdataEndMatchPos == CDATA_END.length()) {
                    inCDATA = false;
                    cdataEndMatchPos = 0;
                    writeStringToBuffer(cdataBuffer.toString());
                    cdataBuffer.setLength(0);
                }
            } else {
                if (cdataEndMatchPos > 0) {
                    writeStringToBuffer(cdataBuffer.toString());
                    cdataBuffer.setLength(0);
                    cdataEndMatchPos = 0;
                }
                if (ch == CDATA_END.charAt(0)) {
                    cdataEndMatchPos = 1;
                    cdataBuffer.append(ch);
                } else {
                    writeStringToBuffer(String.valueOf(ch));
                }
            }
        }

        private void processRegularChar(char ch) throws IOException {
            if (inEntity) {
                processEntityChar(ch);
            } else if (ch == '&') {
                startEntity(ch);
            } else {
                processNonEntityChar(ch);
            }
        }

        private void startEntity(char ch) {
            inEntity = true;
            entityBuffer.setLength(0);
            entityBuffer.append(ch);
            previousChar = ch;
        }

        private void processEntityChar(char ch) throws IOException {
            boolean isValidEntityChar = isValidCharForEntity(entityBuffer.toString(), ch);

            if (ch == ';') {
                entityBuffer.append(ch);
                inEntity = false;
                String entity = entityBuffer.toString();
                String repaired = repairEntity(entity);
                writeStringToBuffer(repaired);
                entityBuffer.setLength(0);
            } else if (!isValidEntityChar || entityBuffer.length() >= MAX_ENTITY_LENGTH) {
                inEntity = false;
                String entity = entityBuffer.toString();
                if (repairUnclosedEntity) {
                    String repaired = repairUnclosedEntity(entity);
                    writeStringToBuffer(repaired);
                } else {
                    writeStringToBuffer(entity);
                }
                entityBuffer.setLength(0);
                processNonEntityChar(ch);
                return;
            } else {
                entityBuffer.append(ch);
            }

            previousChar = ch;
        }

        private boolean isValidCharForEntity(String currentEntity, char nextChar) {
            int len = currentEntity.length();

            if (len == 0) {
                return nextChar == '&';
            }

            if (len == 1) {
                return nextChar == '#' || Character.isLetter(nextChar);
            }

            if (currentEntity.charAt(1) == '#') {
                if (len == 2) {
                    return nextChar == 'x' || nextChar == 'X' || Character.isDigit(nextChar);
                }
                if (len == 3 && (currentEntity.charAt(2) == 'x' || currentEntity.charAt(2) == 'X')) {
                    return isHexDigit(nextChar);
                }
                if (currentEntity.charAt(2) == 'x' || currentEntity.charAt(2) == 'X') {
                    return isHexDigit(nextChar);
                } else {
                    return Character.isDigit(nextChar);
                }
            } else {
                return isValidEntityNameChar(nextChar);
            }
        }

        private String repairEntity(String entity) {
            if (repairDoubleEncodedEntity) {
                String result = tryRepairDoubleEncodedEntity(entity);
                if (result != null) {
                    return result;
                }
            }

            if (entity.startsWith("&#")) {
                return repairNumericEntity(entity);
            } else {
                return repairNamedEntity(entity);
            }
        }

        private String tryRepairDoubleEncodedEntity(String entity) {
            if (entity.equals("&amp;")) {
                return null;
            }

            if (entity.startsWith("&amp;")) {
                String innerEntity = entity.substring(5);
                if (innerEntity.length() > 0) {
                    if (innerEntity.startsWith("#") || isLikelyEntityStart(innerEntity)) {
                        return "&" + innerEntity;
                    }
                }
            }
            return null;
        }

        private boolean isLikelyEntityStart(String s) {
            if (s.isEmpty()) {
                return false;
            }
            char first = s.charAt(0);
            return Character.isLetter(first);
        }

        private String repairNumericEntity(String entity) {
            String numStr = entity.substring(2, entity.length() - 1);

            try {
                int codePoint;
                if (numStr.startsWith("x") || numStr.startsWith("X")) {
                    codePoint = Integer.parseInt(numStr.substring(1), 16);
                } else {
                    codePoint = Integer.parseInt(numStr);
                }

                if (isValidXmlCodePoint(codePoint)) {
                    return entity;
                } else if (repairInvalidNumericEntity) {
                    return "&#xfffd;";
                } else {
                    return entity;
                }
            } catch (NumberFormatException e) {
                if (repairInvalidNumericEntity) {
                    return "&#xfffd;";
                }
                return entity;
            }
        }

        private String repairNamedEntity(String entity) {
            String entityName = entity.substring(1, entity.length() - 1);

            if (XML_PREDEFINED_ENTITIES.contains(entityName)) {
                return entity;
            }

            if (repairUndefinedNamedEntity) {
                String replacement = HTML_ENTITY_REPLACEMENTS.get(entityName);
                if (replacement != null) {
                    return replacement;
                }
            }

            if (repairUnescapedAmpersand) {
                return "&amp;" + entityName + ";";
            }

            return entity;
        }

        private String repairUnclosedEntity(String entity) {
            if (entity.length() < 2) {
                if (repairUnescapedAmpersand && entity.equals("&")) {
                    return "&amp;";
                }
                return entity;
            }

            if (entity.charAt(0) != '&') {
                return entity;
            }

            String content = entity.substring(1);

            if (content.startsWith("#")) {
                return repairUnclosedNumericEntity(content);
            } else {
                return repairUnclosedNamedEntity(content);
            }
        }

        private String repairUnclosedNumericEntity(String content) {
            String numStr = content.substring(1);

            if (numStr.isEmpty()) {
                return "&amp;#";
            }

            int validNumEnd = 0;
            boolean isHex = false;

            if (numStr.startsWith("x") || numStr.startsWith("X")) {
                isHex = true;
                validNumEnd = 1;
                while (validNumEnd < numStr.length() && isHexDigit(numStr.charAt(validNumEnd))) {
                    validNumEnd++;
                }
            } else {
                while (validNumEnd < numStr.length() && Character.isDigit(numStr.charAt(validNumEnd))) {
                    validNumEnd++;
                }
            }

            if (validNumEnd == 0 || (isHex && validNumEnd == 1)) {
                return "&amp;#" + numStr;
            }

            String validNum = numStr.substring(0, validNumEnd);
            String rest = numStr.substring(validNumEnd);

            try {
                int codePoint;
                if (isHex) {
                    codePoint = Integer.parseInt(validNum.substring(1), 16);
                } else {
                    codePoint = Integer.parseInt(validNum);
                }

                if (isValidXmlCodePoint(codePoint)) {
                    return "&#" + validNum + ";" + rest;
                } else if (repairInvalidNumericEntity) {
                    return "&#xfffd;" + rest;
                } else {
                    return "&#" + validNum + ";" + rest;
                }
            } catch (NumberFormatException e) {
                return "&amp;#" + numStr;
            }
        }

        private String repairUnclosedNamedEntity(String content) {
            int validNameEnd = 0;
            while (validNameEnd < content.length() && isValidEntityNameChar(content.charAt(validNameEnd))) {
                validNameEnd++;
            }

            if (validNameEnd == 0) {
                return "&amp;" + content;
            }

            String entityName = content.substring(0, validNameEnd);
            String rest = content.substring(validNameEnd);

            if (XML_PREDEFINED_ENTITIES.contains(entityName)) {
                return "&" + entityName + ";" + rest;
            }

            if (repairUndefinedNamedEntity) {
                String replacement = HTML_ENTITY_REPLACEMENTS.get(entityName);
                if (replacement != null) {
                    return replacement + rest;
                }
            }

            if (repairUnescapedAmpersand) {
                return "&amp;" + entityName + ";" + rest;
            }

            return "&" + entityName + rest;
        }

        private boolean isHexDigit(char ch) {
            return Character.isDigit(ch) ||
                    (ch >= 'a' && ch <= 'f') ||
                    (ch >= 'A' && ch <= 'F');
        }

        private boolean isValidEntityNameChar(char ch) {
            return Character.isLetterOrDigit(ch) || ch == '_' || ch == '-';
        }

        private void processNonEntityChar(char ch) throws IOException {
            boolean replaceQuote = false;
            if (isInvalidQuotationMark(ch)) {
                replaceQuote = shouldReplaceQuotationMark(ch);
            }

            updateTagState(ch, replaceQuote);

            if (replaceQuote) {
                writeStringToBuffer("\"");
            } else if (isValidXmlChar(ch)) {
                writeStringToBuffer(String.valueOf(ch));
            }

            previousChar = ch;
        }

        private void updateTagState(char ch, boolean replaceQuote) {
            if (ch == '<') {
                inTag = true;
                inAttributeValue = false;
                attributeQuoteChar = '\0';
            } else if (ch == '>' && !inAttributeValue) {
                inTag = false;
                attributeQuoteChar = '\0';
            } else if (inTag) {
                char effectiveChar = replaceQuote ? '"' : ch;
                if (!inAttributeValue && (effectiveChar == '"' || effectiveChar == '\'')) {
                    inAttributeValue = true;
                    attributeQuoteChar = effectiveChar;
                    attributeStartedWithCurlyQuote = replaceQuote;
                } else if (inAttributeValue && effectiveChar == attributeQuoteChar) {
                    inAttributeValue = false;
                    attributeQuoteChar = '\0';
                }
            }
        }

        private boolean isInvalidQuotationMark(char ch) {
            return ch == '\u201C' || ch == '\u201D';
        }

        private boolean shouldReplaceQuotationMark(char ch) {
            if (!inTag) {
                return false;
            }

            if (ch == '\u201C') {
                return previousChar == '=';
            } else if (ch == '\u201D') {
                return inAttributeValue && attributeStartedWithCurlyQuote;
            }

            return false;
        }

        private void writeStringToBuffer(String str) throws IOException {
            byte[] bytes = str.getBytes(charset);
            byteBuffer.write(bytes);
        }

        private boolean isValidXmlChar(char ch) {
            return (ch == 0x9 || ch == 0xA || ch == 0xD ||
                    (ch >= 0x20 && ch <= 0xD7FF) ||
                    (ch >= 0xE000 && ch <= 0xFFFD));
        }

        private boolean isValidXmlCodePoint(int codePoint) {
            return codePoint == 0x9 || codePoint == 0xA || codePoint == 0xD ||
                    (codePoint >= 0x20 && codePoint <= 0xD7FF) ||
                    (codePoint >= 0xE000 && codePoint <= 0xFFFD) ||
                    (codePoint >= 0x10000 && codePoint <= 0x10FFFF);
        }

        @Override
        public void close() throws IOException {
            reader.close();
        }
    }
}
