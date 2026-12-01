/*
 * Copyright @ 2026 - present 8x8, Inc.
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

import static org.jitsi.xmpp.extensions.jitsimeet.TranscriptionStatusExtension.Status;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.*;

public class TranscriptionStatusExtensionTest
{
    private static Status statusOf(String value)
    {
        TranscriptionStatusExtension ext = new TranscriptionStatusExtension();
        ext.setAttribute("status", value);
        return ext.getStatus();
    }

    @Test
    public void getStatus()
    {
        for (String value : new String[] { "on", "ON", "On", "oN" })
        {
            assertEquals(Status.ON, statusOf(value), value);
        }
        for (String value : new String[] { "off", "OFF", "Off", "oFf" })
        {
            assertEquals(Status.OFF, statusOf(value), value);
        }
    }

    @Test
    public void getStatusWithUnknownValue()
    {
        // U+FB00 has the upper case "FF".
        for (String value : new String[] { "", "other", "on ", "oﬀ", "Oﬀ" })
        {
            assertThrows(IllegalArgumentException.class, () -> statusOf(value), value);
        }
    }

    @Test
    public void setStatus()
    {
        TranscriptionStatusExtension ext = new TranscriptionStatusExtension();

        ext.setStatus(Status.ON);
        assertEquals(Status.ON, ext.getStatus());

        ext.setStatus(Status.OFF);
        assertEquals(Status.OFF, ext.getStatus());
    }
}
