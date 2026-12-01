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
package org.jitsi.xmpp.extensions.jibri;

import static org.junit.jupiter.api.Assertions.*;

import org.jitsi.xmpp.extensions.*;
import org.junit.jupiter.api.*;

/**
 * Tests for the enum parsers of {@link JibriIq}. A value gives a constant only when it is equal to the name of the
 * constant, ignoring the case of the ASCII letters. Each other value gives UNDEFINED.
 */
public class JibriIqEnumParseTest
{
    /** U+017F, the upper case of which is "S". */
    private static final String LONG_S = "ſ";

    /** U+0131, the upper case of which is "I". */
    private static final String DOTLESS_I = "ı";

    /** U+FB00, the upper case of which is "FF". */
    private static final String LIGATURE_FF = "ﬀ";

    /** U+FB01, the upper case of which is "FI". */
    private static final String LIGATURE_FI = "ﬁ";

    /** U+FB05, the upper case of which is "ST". */
    private static final String LIGATURE_LONG_S_T = "ﬅ";

    /** U+FB06, the upper case of which is "ST". */
    private static final String LIGATURE_ST = "ﬆ";

    @Test
    public void parseAction()
    {
        for (String value : new String[] { "start", "START", "Start", "sTaRt" })
        {
            assertEquals(JibriIq.Action.START, JibriIq.Action.parse(value), value);
        }
        for (String value : new String[] { "stop", "STOP", "Stop", "sToP" })
        {
            assertEquals(JibriIq.Action.STOP, JibriIq.Action.parse(value), value);
        }
        for (String value : new String[] {
            null,
            "",
            "undefined",
            "UNDEFINED",
            "other",
            "start ",
            " start",
            "start\u0000",
            LONG_S + "tart",
            LIGATURE_ST + "art",
            LIGATURE_LONG_S_T + "art",
            LONG_S + "top",
            LIGATURE_ST + "op",
            LIGATURE_LONG_S_T + "op"
        })
        {
            assertEquals(JibriIq.Action.UNDEFINED, JibriIq.Action.parse(value), value);
        }
    }

    @Test
    public void parseRecordingMode()
    {
        for (String value : new String[] { "file", "FILE", "File", "fIlE" })
        {
            assertEquals(JibriIq.RecordingMode.FILE, JibriIq.RecordingMode.parse(value), value);
        }
        for (String value : new String[] { "stream", "STREAM", "Stream", "sTrEaM" })
        {
            assertEquals(JibriIq.RecordingMode.STREAM, JibriIq.RecordingMode.parse(value), value);
        }
        for (String value : new String[] {
            null,
            "",
            "undefined",
            "other",
            "file ",
            LIGATURE_FI + "le",
            "f" + DOTLESS_I + "le",
            "F" + DOTLESS_I + "LE",
            LONG_S + "tream",
            LIGATURE_ST + "ream",
            LIGATURE_LONG_S_T + "ream"
        })
        {
            assertEquals(JibriIq.RecordingMode.UNDEFINED, JibriIq.RecordingMode.parse(value), value);
        }
    }

    @Test
    public void parseRecordingModeDoesNotDependOnDefaultLocale()
        throws Throwable
    {
        DefaultLocale.with(DefaultLocale.TURKISH, () ->
        {
            for (String value : new String[] { "file", "FILE", "File" })
            {
                assertEquals(JibriIq.RecordingMode.FILE, JibriIq.RecordingMode.parse(value), value);
            }
            assertEquals(JibriIq.RecordingMode.UNDEFINED, JibriIq.RecordingMode.parse("f" + DOTLESS_I + "le"));
        });
    }

    @Test
    public void parseFailureReason()
    {
        for (String value : new String[] { "busy", "BUSY", "Busy", "bUsY" })
        {
            assertEquals(JibriIq.FailureReason.BUSY, JibriIq.FailureReason.parse(value), value);
        }
        for (String value : new String[] { "error", "ERROR", "Error", "eRrOr" })
        {
            assertEquals(JibriIq.FailureReason.ERROR, JibriIq.FailureReason.parse(value), value);
        }
        for (String value : new String[] {
            null,
            "",
            "undefined",
            "other",
            "busy ",
            "bu" + LONG_S + "y",
            "BU" + LONG_S + "Y"
        })
        {
            assertEquals(JibriIq.FailureReason.UNDEFINED, JibriIq.FailureReason.parse(value), value);
        }
    }

    @Test
    public void parseStatus()
    {
        for (String value : new String[] { "on", "ON", "On", "oN" })
        {
            assertEquals(JibriIq.Status.ON, JibriIq.Status.parse(value), value);
        }
        for (String value : new String[] { "off", "OFF", "Off", "oFf" })
        {
            assertEquals(JibriIq.Status.OFF, JibriIq.Status.parse(value), value);
        }
        for (String value : new String[] { "pending", "PENDING", "Pending", "pEnDiNg" })
        {
            assertEquals(JibriIq.Status.PENDING, JibriIq.Status.parse(value), value);
        }
        for (String value : new String[] {
            null,
            "",
            "undefined",
            "other",
            "on ",
            "o" + LIGATURE_FF,
            "O" + LIGATURE_FF,
            "pend" + DOTLESS_I + "ng",
            "PEND" + DOTLESS_I + "NG"
        })
        {
            assertEquals(JibriIq.Status.UNDEFINED, JibriIq.Status.parse(value), value);
        }
    }

    @Test
    public void parseStatusDoesNotDependOnDefaultLocale()
        throws Throwable
    {
        DefaultLocale.with(DefaultLocale.TURKISH, () ->
        {
            for (String value : new String[] { "pending", "PENDING", "Pending" })
            {
                assertEquals(JibriIq.Status.PENDING, JibriIq.Status.parse(value), value);
            }
            assertEquals(JibriIq.Status.UNDEFINED, JibriIq.Status.parse("pend" + DOTLESS_I + "ng"));
        });
    }

    /**
     * The same rule applies when the values come from the attributes of a parsed IQ.
     */
    @Test
    public void parseIqWithNonAsciiValues()
        throws Exception
    {
        String iqXml =
            "<iq to='t' from='f' type='set'>" +
                "<jibri xmlns='http://jitsi.org/protocol/jibri'" +
                "   action='" + LONG_S + "tart'" +
                "   recording_mode='" + LIGATURE_FI + "le'" +
                "   status='o" + LIGATURE_FF + "'" +
                "   failure_reason='bu" + LONG_S + "y'" +
                "/>" +
                "</iq>";

        JibriIq jibriIq = IQUtils.parse(iqXml, new JibriIqProvider());

        assertNotNull(jibriIq);
        assertEquals(JibriIq.Action.UNDEFINED, jibriIq.getAction());
        assertEquals(JibriIq.RecordingMode.UNDEFINED, jibriIq.getRecordingMode());
        assertEquals(JibriIq.Status.UNDEFINED, jibriIq.getStatus());
        assertEquals(JibriIq.FailureReason.UNDEFINED, jibriIq.getFailureReason());
    }

    @Test
    public void parseIqWithMixedCaseValues()
        throws Exception
    {
        String iqXml =
            "<iq to='t' from='f' type='set'>" +
                "<jibri xmlns='http://jitsi.org/protocol/jibri'" +
                "   action='Start' recording_mode='FILE' status='Pending' failure_reason='BUSY'" +
                "/>" +
                "</iq>";

        JibriIq jibriIq = IQUtils.parse(iqXml, new JibriIqProvider());

        assertNotNull(jibriIq);
        assertEquals(JibriIq.Action.START, jibriIq.getAction());
        assertEquals(JibriIq.RecordingMode.FILE, jibriIq.getRecordingMode());
        assertEquals(JibriIq.Status.PENDING, jibriIq.getStatus());
        assertEquals(JibriIq.FailureReason.BUSY, jibriIq.getFailureReason());
    }
}
