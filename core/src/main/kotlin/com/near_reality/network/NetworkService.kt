package com.near_reality.network

import io.netty.channel.ChannelFuture
import io.netty.channel.ChannelOption
import org.slf4j.Logger
import org.slf4j.LoggerFactory

/**
 * @author Jire
 * @author John J. Woloszyk
 */
class NetworkService(
    bootstrapFactory: BootstrapFactory = BootstrapFactory()
) {

    private val parentGroup = bootstrapFactory.createParentLoopGroup()
    private val childGroup = bootstrapFactory.createChildLoopGroup()

    private val bootstrap = bootstrapFactory.createServerBootstrap(parentGroup, childGroup)

    fun initialize() {
        bootstrap
            .childOption(ChannelOption.AUTO_READ, true)
            .childHandler(PipelineFactory())
    }

    fun bind(port: Int): ChannelFuture {
        logger.debug("Binding to port {} with group type \"{}\"", port, parentGroup::class.java)
        return bootstrap.bind(port)
    }

    fun listen(port: Int): ChannelFuture =
        bind(port)
            .addListener {
                logger.info("Listening on port {}", port)
            }

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(NetworkService::class.java)
    }

}
