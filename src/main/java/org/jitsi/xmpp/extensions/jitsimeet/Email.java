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
package org.jitsi.xmpp.extensions.jitsimeet;

import org.jitsi.xmpp.extensions.coin.*;
import org.jivesoftware.smack.packet.*;
import org.jivesoftware.smack.parsing.*;
import org.jivesoftware.smack.provider.*;
import org.jivesoftware.smack.util.*;
import org.jivesoftware.smack.xml.*;

import java.io.*;

/**
 * A implementation of a {@link ExtensionElement} for emails.
 *
 * @author Damian Minkov
 */
public class Email
    implements ExtensionElement
{
    public static final String NAMESPACE = "jabber:client";

    public static final String ELEMENT = "email";

    private String address;

    public Email(String address)
    {
        this.address = address;
    }

    /**
     * The value of this email
     *
     * @return the email address
     */
    public String getAddress()
    {
        return address;
    }

    /**
     * Sets the value of this email
     *
     * @param address the address to set
     */
    public void setAddress(String address)
    {
        this.address = address;
    }

    /**
     * Element name.
     * @return element name for this extension.
     */
    public String getElementName()
    {
        return ELEMENT;
    }

    /**
     * Returns the namespace for this extension.
     * @return the namespace for this extension.
     */
    public String getNamespace()
    {
        return NAMESPACE;
    }

    /**
     * Returns xml representation of this extension.
     * @return xml representation of this extension.
     */
    @Override
    public CharSequence toXML(XmlEnvironment enclosingNamespace)
    {
        return new XmlStringBuilder()
            .element(ELEMENT, getAddress());
    }

    /**
     * The provider.
     */
    public static class Provider
        extends ExtensionElementProvider<Email>
    {
        @Override
        public Email parse(XmlPullParser parser, int depth, XmlEnvironment xmlEnvironment)
            throws XmlPullParserException, IOException, SmackParsingException
        {
            // This leaves the parser at the end tag of the element, also when the element has child elements.
            final String address = ParsingUtils.parseTextOfElement(parser, depth);
            if (address == null)
            {
                throw new XmlPullParserException("The element has no text");
            }

            return new Email(address);
        }
    }
}
