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
package org.jitsi.xmpp.extensions;

import java.util.*;
import org.junit.jupiter.api.function.*;

/**
 * Runs test code with a given default locale.
 */
public final class DefaultLocale
{
    /**
     * A locale in which the upper case of "i" is not "I", and the lower case of "I" is not "i".
     */
    public static final Locale TURKISH = Locale.forLanguageTag("tr");

    /**
     * Runs {@code block} with {@code locale} as the default locale, and then restores the previous default locale.
     * The default locale applies to the whole JVM, so tests that run at the same time also see it. Do not use this
     * in tests that run in parallel.
     */
    public static void with(Locale locale, Executable block)
        throws Throwable
    {
        Locale previous = Locale.getDefault();
        Locale.setDefault(locale);
        try
        {
            block.execute();
        }
        finally
        {
            Locale.setDefault(previous);
        }
    }
}
