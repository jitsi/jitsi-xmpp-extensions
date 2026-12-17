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

import org.jivesoftware.smack.packet.*;
import org.jivesoftware.smack.parsing.*;
import org.jivesoftware.smack.provider.*;
import org.jivesoftware.smack.xml.*;

import java.io.*;

/**
 * Parser for ConferenceMediumProvider.
 *
 * @author Sebastien Vincent
 */
public class ConferenceMediumProvider
    extends ExtensionElementProvider<ConferenceMediumPacketExtension>
{
    /**
     * Parses a ConferenceMedium extension sub-packet and creates a {@link
     * ConferenceMediumPacketExtension} instance. At the beginning of the method
     * call, the xml parser will be positioned on the opening element of the
     * packet extension. As required by the smack API, at the end of the method
     * call, the parser will be positioned on the closing element of the packet
     * extension.
     *
     * @param parser an XML parser positioned at the opening
     * <tt>ConferenceMedium</tt> element.
     *
     * @return a new {@link ConferenceMediumPacketExtension} instance.
     * @throws java.lang.Exception if an error occurs parsing the XML.
     */
    @Override
    public ConferenceMediumPacketExtension parse(XmlPullParser parser, int depth, XmlEnvironment xmlEnvironment)
        throws XmlPullParserException, IOException, SmackParsingException
    {
        boolean done = false;
        XmlPullParser.Event eventType;
        String elementName = null;
        String label = parser.getAttributeValue(
                "",
                ConferenceMediumPacketExtension.LABEL_ATTR_NAME);

        if (label == null)
        {
            throw new SmackParsingException.RequiredAttributeMissingException(
                    "Coin medium element must contain entity attribute");
        }

        ConferenceMediumPacketExtension ext =
            new ConferenceMediumPacketExtension("entry", label);

        while (!done)
        {
            eventType = parser.next();
            elementName = parser.getName();

            if (eventType == XmlPullParser.Event.START_ELEMENT)
            {
                switch (elementName)
                {
                case MediaPacketExtension.ELEMENT_DISPLAY_TEXT:
                    ext.setDisplayText(ParsingUtils.parseTextOfElement(parser, parser.getDepth()));
                    break;
                case MediaPacketExtension.ELEMENT_STATUS:
                    ext.setStatus(ParsingUtils.parseTextOfElement(parser, parser.getDepth()));
                    break;
                case MediaPacketExtension.ELEMENT_TYPE:
                    ext.setType(ParsingUtils.parseTextOfElement(parser, parser.getDepth()));
                    break;
                }
            }
            else if (eventType == XmlPullParser.Event.END_ELEMENT)
            {
                // The end tag of the element has the depth of its start tag. A child element can have the same name.
                if (parser.getDepth() == depth)
                {
                    done = true;
                }
            }
        }

        return ext;
    }
}
