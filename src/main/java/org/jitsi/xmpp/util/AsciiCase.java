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
package org.jitsi.xmpp.util;

import org.jetbrains.annotations.*;

/**
 * Lower case conversion and case-insensitive comparison for the ASCII letters only. The result does not depend on the
 * default locale, and a character that is not an ASCII letter is equal only to itself. Use these functions for
 * protocol values (for example the names of enum constants in an XML attribute), where {@link String#toUpperCase()},
 * {@link String#toLowerCase()} and {@link String#equalsIgnoreCase(String)} also map other characters to ASCII letters.
 */
public final class AsciiCase
{
    private AsciiCase()
    {
    }

    private static char toLowerCase(char c)
    {
        return c >= 'A' && c <= 'Z' ? (char) (c + ('a' - 'A')) : c;
    }

    /**
     * Converts the letters 'A' to 'Z' of a string to lower case. Each other character stays the same.
     *
     * @param s the string to convert.
     * @return the converted string.
     */
    @NotNull
    public static String toLowerCase(@NotNull String s)
    {
        char[] chars = s.toCharArray();
        for (int i = 0; i < chars.length; i++)
        {
            chars[i] = toLowerCase(chars[i]);
        }
        return new String(chars);
    }

    /**
     * Compares two strings, ignoring the case of the letters 'A' to 'Z' and 'a' to 'z' only.
     *
     * @return {@code true} if the two strings have the same length and the characters at each position are equal, or
     * are the upper case and the lower case form of the same ASCII letter.
     */
    public static boolean equalsIgnoreCase(@NotNull String a, @NotNull String b)
    {
        int length = a.length();
        if (b.length() != length)
        {
            return false;
        }
        for (int i = 0; i < length; i++)
        {
            if (toLowerCase(a.charAt(i)) != toLowerCase(b.charAt(i)))
            {
                return false;
            }
        }
        return true;
    }

    /**
     * Finds the constant of an enum by its name, ignoring the case of the ASCII letters only.
     *
     * @param enumClass the class of the enum.
     * @param value the string to parse.
     * @return the constant whose name is equal to {@code value} as defined by {@link #equalsIgnoreCase}, or
     * {@code null} if there is no such constant.
     */
    @Nullable
    public static <T extends Enum<T>> T parseEnum(@NotNull Class<T> enumClass, @NotNull String value)
    {
        for (T constant : enumClass.getEnumConstants())
        {
            if (equalsIgnoreCase(constant.name(), value))
            {
                return constant;
            }
        }
        return null;
    }

    /**
     * Does the same as {@link #parseEnum}, but throws an exception if there is no constant with the given name. Use
     * it in place of the {@code valueOf(value.toUpperCase())} method of an enum.
     *
     * @throws IllegalArgumentException if no constant of {@code enumClass} has a name that is equal to {@code value}
     * as defined by {@link #equalsIgnoreCase}.
     */
    @NotNull
    public static <T extends Enum<T>> T enumValueOf(@NotNull Class<T> enumClass, @NotNull String value)
        throws IllegalArgumentException
    {
        T constant = parseEnum(enumClass, value);
        if (constant == null)
        {
            throw new IllegalArgumentException("No enum constant " + enumClass.getCanonicalName() + "." + value);
        }
        return constant;
    }
}
