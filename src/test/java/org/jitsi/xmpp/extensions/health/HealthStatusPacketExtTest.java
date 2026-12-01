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
package org.jitsi.xmpp.extensions.health;

import static org.jitsi.xmpp.extensions.health.HealthStatusPacketExt.Health;
import static org.junit.jupiter.api.Assertions.*;

import org.jitsi.xmpp.extensions.*;
import org.junit.jupiter.api.*;

public class HealthStatusPacketExtTest
{
    @Test
    public void parseHealth()
        throws Throwable
    {
        assertHealthParses();
        DefaultLocale.with(DefaultLocale.TURKISH, HealthStatusPacketExtTest::assertHealthParses);
    }

    private static void assertHealthParses()
    {
        for (String value : new String[] { "healthy", "HEALTHY", "Healthy", "hEaLtHy" })
        {
            assertEquals(Health.HEALTHY, Health.parse(value), value);
        }
        for (String value : new String[] { "unhealthy", "UNHEALTHY", "Unhealthy", "uNhEaLtHy" })
        {
            assertEquals(Health.UNHEALTHY, Health.parse(value), value);
        }
        for (String value : new String[] { null, "", "undefined", "other", "healthy ", "heälthy", "un-healthy" })
        {
            assertEquals(Health.UNDEFINED, Health.parse(value), value);
        }
    }
}
