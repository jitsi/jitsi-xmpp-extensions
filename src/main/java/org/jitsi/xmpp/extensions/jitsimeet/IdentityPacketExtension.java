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

import org.jitsi.utils.logging2.*;
import org.jitsi.xmpp.extensions.coin.*;
import org.jivesoftware.smack.packet.*;
import org.jivesoftware.smack.provider.*;
import org.jivesoftware.smack.util.*;
import org.jivesoftware.smack.xml.*;

import java.io.*;

/**
 * An extension to the Presence used in jitsi-meet when deployed in an
 * authenticated environment, which stores information about a user and the group of a user.
 *
 * The extension looks like the following:
 * <pre>
 *     {@code
 *      <identity>
 *          <user>
 *              <id>some_unique_id</id>
 *              <name>some_name</name>
 *              <avatar>some_url_to_an_avatar</avatar>
 *          </user>
 *          <group>some_unique_id</group>
 *      </identity>
 *     }
 * </pre>
 *
 * @author Nik Vaessen
 */
public class IdentityPacketExtension
    implements ExtensionElement
{

    /**
     * The Logger of this class
     */
    public static final Logger logger = new LoggerImpl(IdentityPacketExtension.class.getName());

    /**
     * The namespace (xmlns attribute) of this identity presence element
     */
    public static final String NAMESPACE = "jabber:client";

    /**
     * The element name of this identity presence element
     */
    public static final String ELEMENT = "identity";

    /**
     * The child element of this identity storing information about the user
     */
    public static final String USER_ELEMENT = "user";

    /**
     * The child element of this identity storing information about the group
     * id
     */
    public static final String GROUP_ELEMENT = "group";

    /**
     * The child element of the user element storing the user id
     */
    public static final String USER_ID_ELEMENT = "id";

    /**
     * The child element of the user element storing the user avatar-url
     */
    public static final String USER_AVATAR_URL_ELEMENT = "avatar";

    /**
     * The child element of the user element storing the user name
     */
    public static final String USER_NAME_ELEMENT = "name";

    /**
     * The unique ID belonging to the user
     */
    private String userId;

    /**
     * The (non-unique) name of the user
     */
    private String userName;

    /**
     * The URL to the avatar set by the user
     */
    private String userAvatarUrl;

    /**
     * The group ID of the group the user belongs to.
     */
    private String groupId;

    /**
     * Create an instance of this identity element, which stores the user's ID,
     * user's name, the user's avatar-url and the group ID the user belongs to
     *
     * @param userId the id of the user
     * @param userName the name of the user
     * @param userAvatarUrl the avatar-url of the user
     * @param groupId the group id of group the user belongs to
     */
    public IdentityPacketExtension(String userId,
                                   String userName,
                                   String userAvatarUrl,
                                   String groupId)
    {
        this.userId = userId;
        this.userName = userName;
        this.userAvatarUrl = userAvatarUrl;
        this.groupId = groupId;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getNamespace()
    {
        return NAMESPACE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String getElementName()
    {
        return ELEMENT;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public CharSequence toXML(XmlEnvironment enclosingNamespace)
    {
        XmlStringBuilder xml = new XmlStringBuilder();

        // begin identity
        xml.openElement(ELEMENT);

        //begin user
        xml.openElement(USER_ELEMENT);

        if (getUserId() != null)
        {
            xml.element(USER_ID_ELEMENT, getUserId());
        }

        if (getUserName() != null)
        {
            xml.element(USER_NAME_ELEMENT, getUserName());
        }

        if (getUserAvatarUrl() != null)
        {
            xml.element(USER_AVATAR_URL_ELEMENT, getUserAvatarUrl());
        }

        // end user
        xml.closeElement(USER_ELEMENT);

        if (getGroupId() != null)
        {
            // begin and end group
            xml.element(GROUP_ELEMENT, getGroupId());
        }

        // end identity
        xml.closeElement(ELEMENT);

        return xml.toString();
    }

    /**
     * Get the unique user ID
     *
     * @return the user ID
     */
    public String getUserId()
    {
        return userId;
    }

    /**
     * Get the name of the user
     *
     * @return the user's name
     */
    public String getUserName()
    {
        return userName;
    }

    /**
     * Get the avatar-url of the user
     *
     * @return the avatar-url
     */
    public String getUserAvatarUrl()
    {
        return userAvatarUrl;
    }

    /**
     * Get the id of the group of the user
     *
     * @return the group id
     */
    public String getGroupId()
    {
        return groupId;
    }

    /**
     * The {@link ExtensionElementProvider} which can create an instance of a
     * {@link IdentityPacketExtension} when given the
     * {@link XmlPullParser} of an identity element
     */
    public static class Provider
        extends ExtensionElementProvider<IdentityPacketExtension>
    {
        /**
         * {@inheritDoc}
         */
        @Override
        public IdentityPacketExtension parse(XmlPullParser parser,
                                             int depth, XmlEnvironment xmlEnvironment)
        {
            String currentTag = parser.getName();

            if (!NAMESPACE.equals(parser.getNamespace()))
            {
                return null;
            }
            else if (!ELEMENT.equals(currentTag))
            {
                return null;
            }

            String userId = null;
            String userName = null;
            String userAvatarUrl = null;
            String groupId = null;

            // Only the first user element that is a direct child of the identity element has the user data. The
            // elements in other child elements (for example a creator_user element) are not a part of it.
            boolean done = false;
            boolean userSeen = false;
            boolean inUser = false;

            try
            {
                do
                {
                    XmlPullParser.Event eventType = parser.next();

                    if (eventType == XmlPullParser.Event.START_ELEMENT)
                    {
                        int elementDepth = parser.getDepth();
                        String name = parser.getName();

                        if (elementDepth == depth + 1)
                        {
                            if (USER_ELEMENT.equals(name) && !userSeen)
                            {
                                userSeen = true;
                                inUser = true;
                            }
                            else if (GROUP_ELEMENT.equals(name) && groupId == null)
                            {
                                groupId = ParsingUtils.parseTextOfElement(parser, elementDepth);
                            }
                        }
                        else if (inUser && elementDepth == depth + 2)
                        {
                            switch (name)
                            {
                                case USER_AVATAR_URL_ELEMENT:
                                    if (userAvatarUrl == null)
                                    {
                                        userAvatarUrl = ParsingUtils.parseTextOfElement(parser, elementDepth);
                                    }
                                    break;
                                case USER_ID_ELEMENT:
                                    if (userId == null)
                                    {
                                        userId = ParsingUtils.parseTextOfElement(parser, elementDepth);
                                    }
                                    break;
                                case USER_NAME_ELEMENT:
                                    if (userName == null)
                                    {
                                        userName = ParsingUtils.parseTextOfElement(parser, elementDepth);
                                    }
                                    break;
                                default:
                                    break;
                            }
                        }
                    }
                    else if (eventType == XmlPullParser.Event.END_ELEMENT)
                    {
                        // The end tag of the element has the depth of its start tag. A child element can have the
                        // same name.
                        if (parser.getDepth() == depth)
                        {
                            done = true;
                        }
                        else if (parser.getDepth() == depth + 1)
                        {
                            inUser = false;
                        }
                    }
                }
                while (!done);
            }
            catch (XmlPullParserException | IOException e)
            {
                logger.warn("failed to parse IdentityExtension", e);
            }

            return new IdentityPacketExtension(userId, userName, userAvatarUrl, groupId);
        }
    }
}

