package org.vrs.telephone.listener

import org.asteriskjava.AsteriskVersion
import org.asteriskjava.manager.ManagerConnection
import org.asteriskjava.manager.ManagerConnectionState
import org.asteriskjava.manager.ManagerEventListener
import org.asteriskjava.manager.ResponseEvents
import org.asteriskjava.manager.SendActionCallback
import org.asteriskjava.manager.SendEventGeneratingActionCallback
import org.asteriskjava.manager.action.EventGeneratingAction
import org.asteriskjava.manager.action.ManagerAction
import org.asteriskjava.manager.event.ManagerEvent
import org.asteriskjava.manager.internal.ResponseEventsImpl
import org.asteriskjava.manager.response.ManagerResponse
import java.net.InetAddress
import java.nio.charset.Charset

class FakeManagerConnection : ManagerConnection {
    private val listeners: MutableList<ManagerEventListener> = mutableListOf()

    override fun getHostname(): String = ""

    override fun getPort(): Int = 0

    override fun getUsername(): String = ""

    override fun getPassword(): String = ""

    override fun getVersion(): AsteriskVersion = AsteriskVersion.DEFAULT_VERSION

    override fun setEncoding(p0: Charset?) {
    }

    override fun getEncoding(): Charset = Charset.defaultCharset()

    override fun isSsl(): Boolean = false

    override fun getLocalAddress(): InetAddress = InetAddress.getLoopbackAddress()

    override fun getLocalPort(): Int = 0

    override fun getRemoteAddress(): InetAddress = InetAddress.getLoopbackAddress()

    override fun getRemotePort(): Int = 0

    override fun registerUserEventClass(p0: Class<out ManagerEvent>?) {
    }

    override fun setSocketTimeout(p0: Int) {
    }

    override fun setSocketReadTimeout(p0: Int) {
    }

    override fun setKeepAliveAfterAuthenticationFailure(p0: Boolean) {
    }

    override fun login() {
    }

    override fun login(p0: String?) {
    }

    override fun logoff() {
    }

    override fun getProtocolIdentifier(): String = ""

    override fun getState(): ManagerConnectionState = ManagerConnectionState.DISCONNECTED

    override fun sendAction(p0: ManagerAction?): ManagerResponse = ManagerResponse()

    override fun sendAction(p0: ManagerAction?, p1: Long): ManagerResponse = ManagerResponse()

    override fun sendAction(p0: ManagerAction?, p1: SendActionCallback?) {
    }

    override fun sendEventGeneratingAction(p0: EventGeneratingAction?): ResponseEvents = ResponseEventsImpl()

    override fun sendEventGeneratingAction(p0: EventGeneratingAction?, p1: Long): ResponseEvents = ResponseEventsImpl()

    override fun sendEventGeneratingAction(p0: EventGeneratingAction?, p1: SendEventGeneratingActionCallback?) {
    }

    override fun addEventListener(listener: ManagerEventListener?) {
        listener?.also { listeners.add(it) }
    }

    override fun removeEventListener(listener: ManagerEventListener?) {
        listener?.also { listeners.remove(it) }
    }

    override fun deregisterEventClass(p0: Class<out ManagerEvent>?) {
    }
}