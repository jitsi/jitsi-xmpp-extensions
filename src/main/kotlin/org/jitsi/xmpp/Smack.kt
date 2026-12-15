/*
 * Copyright @ 2024 - present 8x8, Inc.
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
package org.jitsi.xmpp

import org.jitsi.utils.logging2.createLogger
import org.jitsi.xmpp.extensions.jitsimeet.AbstractMuteIq
import org.jitsi.xmpp.extensions.jitsimeet.MuteDesktopIq
import org.jitsi.xmpp.extensions.jitsimeet.MuteDesktopIqProvider
import org.jitsi.xmpp.extensions.jitsimeet.MuteIq
import org.jitsi.xmpp.extensions.jitsimeet.MuteIqProvider
import org.jitsi.xmpp.extensions.jitsimeet.MuteVideoIq
import org.jitsi.xmpp.extensions.jitsimeet.MuteVideoIqProvider
import org.jitsi.xmpp.stringprep.JitsiXmppStringprep
import org.jivesoftware.smack.SmackConfiguration
import org.jivesoftware.smack.parsing.ExceptionLoggingCallback
import org.jivesoftware.smack.provider.ProviderManager
import org.jivesoftware.smack.roster.Roster
import org.jivesoftware.smackx.bytestreams.socks5.Socks5Proxy
import org.jxmpp.JxmppContext
import org.jxmpp.jid.impl.JidCreate

object Smack {
    val logger = createLogger()

    /**
     * The maximum number of bare JIDs for which a [Roster] keeps the presence of entities that are not in the roster.
     * Smack creates a roster for each connection and keeps the last presences of other entities in it. The presences
     * of entities that are not in the roster are not used, so the limit is the smallest valid value. The default limit
     * is 1024 bare JIDs, with up to 32 resources each. The value 0 is not valid in Smack: the constructor of its cache
     * throws an exception for it.
     */
    const val NON_ROSTER_PRESENCE_MAP_MAX_SIZE = 1

    /**
     * The maximum number of presences (resources) that a [Roster] keeps for one entity that is not in the roster. The
     * default is 32. The value must be at least 1. This limit and [NON_ROSTER_PRESENCE_MAP_MAX_SIZE] together limit the
     * number of presences that a roster keeps for entities that are not in it.
     */
    const val NON_ROSTER_ENTITY_PRESENCES_MAX_SIZE = 1

    fun initialize(useJitsiXmppStringprep: Boolean = true) {
        // An XMPP stream is one XML document for the lifetime of the connection, and most limits of the JDK XML parser
        // count for each document. Remove or raise the limits. The value 0 means "no limit".
        logger.info("Setting XML parsing limits.")
        System.setProperty("jdk.xml.entityExpansionLimit", "0")
        System.setProperty("jdk.xml.maxOccurLimit", "0")
        System.setProperty("jdk.xml.totalEntitySizeLimit", "0")
        System.setProperty("jdk.xml.entityReplacementLimit", "0")
        // The defaults of these two are "no limit" up to JDK 23, and 100000 and 100 from JDK 24. The parser counts
        // each built-in entity reference (for example "&amp;") against "jdk.xml.maxGeneralEntitySizeLimit".
        System.setProperty("jdk.xml.maxGeneralEntitySizeLimit", "0")
        System.setProperty("jdk.xml.maxElementDepth", "0")
        // Do not use 0 for "jdk.xml.maxXMLNameLimit": JDK 17 and older reject each namespace with it. The other
        // property gets the same value.
        System.setProperty("jdk.xml.maxXMLNameLimit", Int.MAX_VALUE.toString())
        System.setProperty("jdk.xml.elementAttributeLimit", Int.MAX_VALUE.toString())

        if (useJitsiXmppStringprep) {
            // Force XmppStringPrepUtil to load before we override the context, otherwise it gets reverted.
            // https://github.com/igniterealtime/jxmpp/pull/44
            JidCreate.from("example")
            logger.info("Using JitsiXmppStringprep.")
            JxmppContext.setDefaultXmppStringprep(JitsiXmppStringprep.INSTANCE)
        }

        // if there is a parsing error, do not break the connection to the server(the default behaviour) as we need
        // it for the other conferences.
        SmackConfiguration.setDefaultParsingExceptionCallback(ExceptionLoggingCallback())
        // This must run before Smack creates the roster of a connection, because a roster reads the limit when it is
        // created.
        Roster.setDefaultNonRosterPresenceMapMaxSize(NON_ROSTER_PRESENCE_MAP_MAX_SIZE)
        Roster.setDefaultNonRosterEntityPresencesMaxSize(NON_ROSTER_ENTITY_PRESENCES_MAX_SIZE)
        Socks5Proxy.setLocalSocks5ProxyEnabled(false)
    }

    fun registerMuteIqProviders() {
        ProviderManager.addIQProvider(AbstractMuteIq.ELEMENT, MuteIq.NAMESPACE, MuteIqProvider())
        ProviderManager.addIQProvider(AbstractMuteIq.ELEMENT, MuteVideoIq.NAMESPACE, MuteVideoIqProvider())
        ProviderManager.addIQProvider(AbstractMuteIq.ELEMENT, MuteDesktopIq.NAMESPACE, MuteDesktopIqProvider())
    }
}
