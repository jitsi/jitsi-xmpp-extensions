/*
 * Copyright @ 2022 - present 8x8, Inc.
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
package org.jitsi.xmpp.extensions.colibri2;

import org.jitsi.xmpp.extensions.*;
import org.jivesoftware.smack.parsing.*;
import org.junit.jupiter.api.*;

import java.util.*;

import static org.jivesoftware.smack.util.PacketParserUtils.getParserFor;
import static org.junit.jupiter.api.Assertions.*;

public class Colibri2ErrorExtensionTest
{
    private static final Colibri2Error.Provider provider = new Colibri2Error.Provider();

    private static String lower(Colibri2Error.Reason reason)
    {
        return reason.name().toLowerCase(Locale.ROOT);
    }

    @Test
    public void parseingTest()
            throws Exception
    {
        assertThrows(SmackParsingException.class, () ->
                provider.parse(getParserFor("<error xmlns='jitsi:colibri2' reason='invalid'/>")));

        Colibri2Error e;
        e = provider.parse(getParserFor("<error xmlns='jitsi:colibri2' reason='conference_not_found'/>"));
        assertNotNull(e);
        assertEquals(Colibri2Error.Reason.CONFERENCE_NOT_FOUND, e.getReason());

        e = provider.parse(getParserFor("<error xmlns='jitsi:colibri2' reason='CONFERENCE_not_FOUND'/>"));
        assertNotNull(e);
        assertEquals(Colibri2Error.Reason.CONFERENCE_NOT_FOUND, e.getReason());

        e = provider.parse(getParserFor("<error xmlns='jitsi:colibri2'/>"));
        assertNotNull(e);
        assertEquals(Colibri2Error.Reason.UNSPECIFIED, e.getReason());
    }

    @Test
    public void parseReason()
        throws Exception
    {
        for (Colibri2Error.Reason reason : Colibri2Error.Reason.values())
        {
            String lower = lower(reason);
            String mixed = lower.substring(0, 1).toUpperCase(Locale.ROOT) + lower.substring(1);
            for (String value : new String[] { lower, reason.name(), mixed })
            {
                assertEquals(reason, Colibri2Error.Reason.parseString(value), value);
                assertEquals(
                    reason,
                    provider.parse(getParserFor("<error xmlns='jitsi:colibri2' reason='" + value + "'/>")).getReason(),
                    value);
            }
        }

        assertEquals(Colibri2Error.Reason.UNSPECIFIED, Colibri2Error.Reason.parseString(null));

        // U+0131, U+017F, U+FB01 and U+FB06 have the upper case "I", "S", "FI" and "ST".
        for (String value : new String[] {
            "",
            "other",
            "unspecified ",
            "conference_already_exısts",
            "conference_already_exiſts",
            "conference_already_exiﬆs",
            "feature_not_ımplemented",
            "graceful_ſhutdown",
            "unknown_endpoınt",
            "unspeciﬁed"
        })
        {
            assertThrows(IllegalArgumentException.class, () -> Colibri2Error.Reason.parseString(value), value);
            assertThrows(
                SmackParsingException.class,
                () -> provider.parse(getParserFor("<error xmlns='jitsi:colibri2' reason='" + value + "'/>")),
                value);
        }
    }

    @Test
    public void parseReasonDoesNotDependOnDefaultLocale()
        throws Throwable
    {
        DefaultLocale.with(DefaultLocale.TURKISH, () ->
        {
            for (Colibri2Error.Reason reason : Colibri2Error.Reason.values())
            {
                for (String value : new String[] { lower(reason), reason.name() })
                {
                    assertEquals(reason, Colibri2Error.Reason.parseString(value), value);
                }
                // The value that the constructor writes is the same in each locale.
                assertEquals(lower(reason), new Colibri2Error(reason).getAttributeAsString("reason"));
                assertEquals(reason, new Colibri2Error(reason).getReason());
            }
        });
    }
}
