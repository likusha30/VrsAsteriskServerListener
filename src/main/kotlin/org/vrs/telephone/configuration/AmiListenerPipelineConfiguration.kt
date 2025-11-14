package org.vrs.telephone.configuration

import org.asteriskjava.manager.event.CdrEvent
import org.asteriskjava.manager.event.DialEvent
import org.asteriskjava.manager.event.NewChannelEvent
import org.asteriskjava.manager.event.NewStateEvent
import org.asteriskjava.manager.event.VarSetEvent
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.vrs.telephone.listener.pipeline.AmiPipeline
import org.vrs.telephone.listener.pipeline.steps.AmiPipelineSubStep
import org.vrs.telephone.listener.pipeline.steps.PipelineEntryPointStep
import org.vrs.telephone.listener.pipeline.steps.echo.CdrEventsFlowEchoStep
import org.vrs.telephone.listener.pipeline.steps.echo.DialEventEchoFlowStep
import org.vrs.telephone.listener.pipeline.steps.echo.NewChannelEventFlowEchoStep
import org.vrs.telephone.listener.pipeline.steps.echo.NewStateEventFlowEchoStep
import org.vrs.telephone.listener.pipeline.steps.echo.VarSetEventEchoFlowStep

@Configuration
@ConditionalOnProperty("vrs.listener.mode", havingValue = "default", matchIfMissing = true)
class AmiListenerPipelineConfiguration {
    @Bean
    fun channelEventsFlow(steps: List<AmiPipelineSubStep<NewChannelEvent>>) : AmiPipeline<NewChannelEvent> = AmiPipeline(step = PipelineEntryPointStep(steps))

    @Bean
    fun newStateEventsFlow(steps: List<AmiPipelineSubStep<NewStateEvent>>): AmiPipeline<NewStateEvent> = AmiPipeline(step = PipelineEntryPointStep(steps))

    @Bean
    fun cdrEventsFlow(steps: List<AmiPipelineSubStep<CdrEvent>>): AmiPipeline<CdrEvent> = AmiPipeline(step = PipelineEntryPointStep(steps))

    @Bean
    fun varSetEventsFlow(steps: List<AmiPipelineSubStep<VarSetEvent>>): AmiPipeline<VarSetEvent> = AmiPipeline(step = PipelineEntryPointStep(steps))
    @Bean
    fun dialEventEventsFlow(steps: List<AmiPipelineSubStep<DialEvent>>): AmiPipeline<DialEvent> = AmiPipeline(step = PipelineEntryPointStep(steps))
}

@Configuration
@ConditionalOnProperty("vrs.listener.mode", havingValue = "echo", matchIfMissing = false)
class AmiListenerPipelineEchoConfiguration {
    @Bean
    fun channelEventsFlow(step: NewChannelEventFlowEchoStep) = AmiPipeline(step = step)

    @Bean
    fun newStateEventsFlow(step: NewStateEventFlowEchoStep) = AmiPipeline(step = step)

    @Bean
    fun cdrEventsFlow(step: CdrEventsFlowEchoStep): AmiPipeline<CdrEvent> = AmiPipeline(step = step)

    @Bean
    fun varSetEventsFlow(step: VarSetEventEchoFlowStep): AmiPipeline<VarSetEvent> = AmiPipeline(step = step)

    @Bean
    fun dialEventEventsFlow(step: DialEventEchoFlowStep): AmiPipeline<DialEvent> = AmiPipeline(step = step)
}