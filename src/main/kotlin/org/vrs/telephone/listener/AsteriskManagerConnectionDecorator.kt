package org.vrs.telephone.listener

import org.asteriskjava.manager.ManagerConnection
import org.asteriskjava.manager.ManagerEventListener
import org.springframework.beans.factory.DisposableBean
import org.springframework.beans.factory.InitializingBean

class AsteriskManagerConnectionDecorator(
    private val managerConnection: ManagerConnection,
    private val listeners: List<ManagerEventListener>,
) : InitializingBean, DisposableBean, ManagerConnection by managerConnection {
    override fun afterPropertiesSet() {
        managerConnection.login()
        listeners.forEach { managerConnection.addEventListener(it) }
    }

    override fun destroy() {
        managerConnection.logoff()
    }
}