package org.vrs.telephone.websocket.service

import xyz.downgoon.snowflake.Snowflake

class SnowFlakeGenerator : IdGenerator {
    private val snowflake = Snowflake(1, 1)
    override fun nextId(): Long = snowflake.nextId()
}