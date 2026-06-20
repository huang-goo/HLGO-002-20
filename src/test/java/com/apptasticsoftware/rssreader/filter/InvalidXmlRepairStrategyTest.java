package com.apptasticsoftware.rssreader.filter;

import com.apptasticsoftware.rssreader.RssReader;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class InvalidXmlRepairStrategyTest {

    @Test
    void testUnescapedAmpersand() {
        var fileInputStream = fromFile("filter/rss-unescaped-ampersand.xml");
        var list = new RssReader()
                .addFeedFilter(new InvalidXmlRepairStrategy())
                .read(fileInputStream)
                .collect(Collectors.toList());

        assertEquals(2, list.size());
        assertEquals("Test Feed - Unescaped Ampersand", list.get(0).getChannel().getTitle());
        assertEquals("Tom & Jerry & Friends", list.get(0).getChannel().getDescription());
        assertEquals("Item with & in title", list.get(0).getTitle().orElse(""));
        assertEquals("Description with & and more text", list.get(0).getDescription().orElse(""));
    }

    @Test
    void testUnclosedEntities() {
        var fileInputStream = fromFile("filter/rss-unclosed-entities.xml");
        var list = new RssReader()
                .addFeedFilter(new InvalidXmlRepairStrategy())
                .read(fileInputStream)
                .collect(Collectors.toList());

        assertEquals(2, list.size());
        assertEquals("Test Feed - Unclosed Entities", list.get(0).getChannel().getTitle());
        assertTrue(list.get(0).getChannel().getDescription().contains("Entity without semicolon:"));
    }

    @Test
    void testInvalidNumericEntities() {
        var fileInputStream = fromFile("filter/rss-invalid-numeric-entities.xml");
        var list = new RssReader()
                .addFeedFilter(new InvalidXmlRepairStrategy())
                .read(fileInputStream)
                .collect(Collectors.toList());

        assertEquals(2, list.size());
        assertEquals("Test Feed - Invalid Numeric Entities", list.get(0).getChannel().getTitle());
    }

    @Test
    void testUndefinedNamedEntities() {
        var fileInputStream = fromFile("filter/rss-undefined-named-entities.xml");
        var list = new RssReader()
                .addFeedFilter(new InvalidXmlRepairStrategy())
                .read(fileInputStream)
                .collect(Collectors.toList());

        assertEquals(2, list.size());
        assertEquals("Test Feed - Undefined Named Entities", list.get(0).getChannel().getTitle());
    }

    @Test
    void testDoubleEncodedEntities() {
        var fileInputStream = fromFile("filter/rss-double-encoded-entities.xml");
        var list = new RssReader()
                .addFeedFilter(new InvalidXmlRepairStrategy())
                .read(fileInputStream)
                .collect(Collectors.toList());

        assertEquals(2, list.size());
        assertEquals("Test Feed - Double Encoded Entities", list.get(0).getChannel().getTitle());
    }

    @Test
    void testInvalidXmlCharacter0x6() {
        var fileInputStream = fromFile("filter/rss-invalid-xml-character-0x6.xml");
        var list = new RssReader()
                .addFeedFilter(new InvalidXmlRepairStrategy())
                .read(fileInputStream)
                .collect(Collectors.toList());
        assertEquals(25, list.size());
    }

    @Test
    void testInvalidXmlEscapeString() {
        var fileInputStream = fromFile("filter/rss-invalid-xml-escape-string.xml");
        var list = new RssReader()
                .addFeedFilter(new InvalidXmlRepairStrategy())
                .read(fileInputStream)
                .collect(Collectors.toList());

        assertEquals(10, list.size());
        assertEquals("Myrskylän kunta", list.get(0).getChannel().getTitle());
    }

    @Test
    void testInvalidXmlEscapeStringWithinCdata() {
        var fileInputStream = fromFile("filter/rss-invalid-xml-escape-string-within-cdata.xml");
        var list = new RssReader()
                .addFeedFilter(new InvalidXmlRepairStrategy())
                .read(fileInputStream)
                .collect(Collectors.toList());

        assertEquals(1, list.size());
        var item = list.get(0);

        assertEquals("Regular text with ä entity should be converted",
                item.getTitle().orElse(""));
        assertEquals("Text with &auml; entity inside CDATA should remain as &auml;",
                item.getChannel().getDescription());
        assertEquals("Another CDATA section with &auml; and &ouml; entities",
                item.getDescription().orElse(""));
    }

    @Test
    void testCdataEndingWithTripleRightSquareBrackets() {
        var items = new RssReader()
                .addFeedFilter(new InvalidXmlRepairStrategy())
                .read(fromFile("filter/rss-cdata-ending-triple-right-square-brackets.xml"))
                .collect(Collectors.toList());

        assertEquals(20, items.size());
    }

    @Test
    void testInvalidQuotationMark() {
        var items = new RssReader()
                .addFeedFilter(new InvalidXmlRepairStrategy())
                .read(fromFile("filter/atom-invalid-xml-quotation-mark.xml"))
                .collect(Collectors.toList());

        assertEquals(3, items.size());
        var item = items.get(0);
        assertEquals("M 3.2, \"Mona\" Passage", item.getTitle().orElse(""));
        assertEquals("http://example.org/2005/09/09/atom01", item.getLink().orElse(""));
    }

    @Test
    void testCustomRepairOptions() {
        var strategy = new InvalidXmlRepairStrategy(
                true,
                false,
                true,
                true,
                false
        );

        var fileInputStream = fromFile("filter/rss-unescaped-ampersand.xml");
        var list = new RssReader()
                .addFeedFilter(strategy)
                .read(fileInputStream)
                .collect(Collectors.toList());

        assertEquals(2, list.size());
    }

    private InputStream fromFile(String fileName) {
        return getClass().getClassLoader().getResourceAsStream(fileName);
    }
}
