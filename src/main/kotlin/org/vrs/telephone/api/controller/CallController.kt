package org.vrs.telephone.api.controller

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.http.ResponseEntity
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.vrs.telephone.api.controller.dto.ExternalCallResponse
import org.vrs.telephone.api.service.CallService

@RestController
@RequestMapping("sip")
@Validated
class CallController(
    private val callService: CallService
) {
    @PostMapping("/{lineNumber}/external/{destination}")
    fun externalCall(
        @Valid @PathVariable @NotBlank lineNumber: String,
        @Valid @PathVariable @NotBlank destination: String,
    ): ResponseEntity<ExternalCallResponse> = callService.doCall(
        destination = destination,
        lineNumber = lineNumber
    ).let { ResponseEntity.ok(it) }
}