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
package org.jitsi.xmpp.extensions.jibri;

import static org.jitsi.xmpp.extensions.jibri.JibriBusyStatusPacketExt.BusyStatus;
import static org.junit.jupiter.api.Assertions.*;

import org.jitsi.xmpp.extensions.*;
import org.junit.jupiter.api.*;

public class JibriBusyStatusPacketExtTest
{
    @Test
    public void parseBusyStatus()
    {
        for (String value : new String[] { "idle", "IDLE", "Idle", "iDlE" })
        {
            assertEquals(BusyStatus.IDLE, BusyStatus.parse(value), value);
        }
        for (String value : new String[] { "busy", "BUSY", "Busy", "bUsY" })
        {
            assertEquals(BusyStatus.BUSY, BusyStatus.parse(value), value);
        }
        // U+0131 and U+017F have the upper case "I" and "S".
        for (String value : new String[] { null, "", "undefined", "other", "idle ", "ıdle", "buſy" })
        {
            assertEquals(BusyStatus.UNDEFINED, BusyStatus.parse(value), value);
        }
    }

    @Test
    public void parseBusyStatusDoesNotDependOnDefaultLocale()
        throws Throwable
    {
        DefaultLocale.with(DefaultLocale.TURKISH, () ->
        {
            for (String value : new String[] { "idle", "IDLE", "Idle" })
            {
                assertEquals(BusyStatus.IDLE, BusyStatus.parse(value), value);
            }
        });
    }

    @Test
    public void getStatusFromAttribute()
    {
        JibriBusyStatusPacketExt ext = new JibriBusyStatusPacketExt();

        ext.setAttribute("status", "Idle");
        assertEquals(BusyStatus.IDLE, ext.getStatus());

        ext.setAttribute("status", "ıdle");
        assertEquals(BusyStatus.UNDEFINED, ext.getStatus());
    }
}
