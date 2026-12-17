/*
 * Copyright @ 2018 - present 8x8, Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.jitsi.xmpp.extensions.coin;

import org.jivesoftware.smack.parsing.SmackParsingException;
import org.jivesoftware.smack.xml.XmlPullParser;
import org.jivesoftware.smack.xml.XmlPullParserException;

import java.io.IOException;

public class ParsingUtils
{
    /**
     * Reads the text of the element that the parser is in, and leaves the parser at the end tag of that element. The
     * content of a child element is not a part of the text. The text before and after child elements, including white
     * space, is joined.
     *
     * @param parser the parser, at the start tag of the element or in its content.
     * @param depth the depth of the element.
     *
     * @return the text of the element, or <tt>null</tt> if the element has no text at its own depth.
     *
     * @throws XmlPullParserException if the document ends before the end tag of the element.
     * @throws IOException if the parser cannot read the document.
     */
    public static String parseTextOfElement(XmlPullParser parser, int depth)
            throws XmlPullParserException, IOException
    {
        StringBuilder text = null;

        while (true)
        {
            XmlPullParser.Event eventType = parser.next();

            if (eventType == XmlPullParser.Event.TEXT_CHARACTERS)
            {
                if (parser.getDepth() == depth)
                {
                    if (text == null)
                    {
                        text = new StringBuilder();
                    }
                    text.append(parser.getText());
                }
            }
            else if (eventType == XmlPullParser.Event.END_ELEMENT)
            {
                if (parser.getDepth() == depth)
                {
                    return text == null ? null : text.toString();
                }
            }
            else if (eventType == XmlPullParser.Event.END_DOCUMENT)
            {
                throw new XmlPullParserException("The document ends in an element");
            }
        }
    }

    /**
     * Returns the content of the next {@link XmlPullParser.Event#TEXT_CHARACTERS} element that
     * we encounter in <tt>parser</tt>.
     *
     * @param parser the parse that we'll be probing for text.
     *
     * @return the content of the next {@link XmlPullParser.Event#TEXT_CHARACTERS} element we
     * come across or <tt>null</tt> if we encounter a closing tag first.
     *
     * @throws java.lang.Exception if an error occurs parsing the XML.
     *
     * @deprecated This method stops at the first end tag, which can be the end tag of a child element. Use
     * {@link #parseTextOfElement(XmlPullParser, int)}.
     */
    @Deprecated
    public static String parseText(XmlPullParser parser)
            throws XmlPullParserException, IOException, SmackParsingException
    {
        boolean done = false;

        XmlPullParser.Event eventType;
        String text = null;

        while (!done)
        {
            eventType = parser.next();

            if (eventType == XmlPullParser.Event.TEXT_CHARACTERS)
            {
                text = parser.getText();
            }
            else if (eventType == XmlPullParser.Event.END_ELEMENT)
            {
                done = true;
            }
        }

        return text;
    }
}
