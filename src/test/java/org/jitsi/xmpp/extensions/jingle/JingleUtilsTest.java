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
package org.jitsi.xmpp.extensions.jingle;

import static org.junit.jupiter.api.Assertions.*;

import org.jitsi.utils.MediaType;
import org.jitsi.xmpp.extensions.*;
import org.junit.jupiter.api.Test;

public class JingleUtilsTest
{
    private static MediaType mediaTypeOf(String media)
    {
        RtpDescriptionPacketExtension description = new RtpDescriptionPacketExtension();
        description.setMedia(media);

        ContentPacketExtension content = new ContentPacketExtension();
        content.setName("content-name");
        content.addChildExtension(description);

        return JingleUtils.getMediaType(content);
    }

    private static void assertMediaTypes()
    {
        for (String value : new String[] { "audio", "AUDIO", "Audio" })
        {
            assertEquals(MediaType.AUDIO, mediaTypeOf(value), value);
        }
        for (String value : new String[] { "video", "VIDEO", "Video" })
        {
            assertEquals(MediaType.VIDEO, mediaTypeOf(value), value);
        }
        for (String value : new String[] { "application", "APPLICATION", "Application" })
        {
            assertEquals(MediaType.DATA, mediaTypeOf(value), value);
        }
    }

    @Test
    public void getMediaType()
    {
        assertMediaTypes();
    }

    @Test
    public void getMediaTypeDoesNotDependOnDefaultLocale()
        throws Throwable
    {
        DefaultLocale.with(DefaultLocale.TURKISH, JingleUtilsTest::assertMediaTypes);
    }
}
