package org.vrs.telephone.dao

import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate
import org.springframework.stereotype.Repository
import org.vrs.telephone.listener.call.CallDirection
import org.vrs.telephone.listener.events.SummaryEvent
import java.time.Duration
import java.time.OffsetDateTime
import java.time.ZoneOffset

@Repository
class CallHistoryDao(
    private val jdbcTemplate: NamedParameterJdbcTemplate
) {
    fun save(summaryEvent: SummaryEvent) {
        jdbcTemplate.update(
            INSERT_QUERY,
            mapOf(
                "vrsId" to summaryEvent.vrsId,
                "asteriskId" to summaryEvent.asteriskId,
                "direction" to summaryEvent.direction.name,
                "callerId" to summaryEvent.callerId,
                "destinationId" to summaryEvent.destinationId,
                "durationSeconds" to summaryEvent.duration.toSeconds(),
                "recordFileName" to summaryEvent.recordFileName,
                "startedAt" to OffsetDateTime.ofInstant(summaryEvent.startedAt, ZoneOffset.UTC),
                "finishedAt" to OffsetDateTime.ofInstant(summaryEvent.finishedAt, ZoneOffset.UTC),
                "answeredAt" to summaryEvent.answeredAt?.let { OffsetDateTime.ofInstant(it, ZoneOffset.UTC) }
            )
        )
    }

    fun findByAsteriskId(asteriskId: String): SummaryEvent? =
        jdbcTemplate.query(
            SELECT_BY_ASTERISK_ID_QUERY,
            mapOf("asteriskId" to asteriskId)
        )
        { rs, _ ->
            SummaryEvent(
                vrsId = rs.getLong("VRS_ID"),
                asteriskId = rs.getString("ASTERISK_ID"),
                direction = CallDirection.of(rs.getString("direction")),
                callerId = rs.getString("CALLER_ID"),
                destinationId = rs.getString("DESTINATION_ID"),
                duration = Duration.ofSeconds(rs.getLong("DURATION_SECONDS")),
                recordFileName = rs.getString("RECORD_FILE_NAME"),
                startedAt = rs.getTimestamp("STARTED_AT").toInstant(),
                finishedAt = rs.getTimestamp("FINISHED_AT").toInstant(),
                answeredAt = rs.getTimestamp("ANSWERED_AT")?.toInstant(),
            )
        }.firstOrNull()
}

private const val INSERT_QUERY = """
    INSERT INTO VRS_CALL_SUMMARY(
        VRS_ID,ASTERISK_ID,DIRECTION,CALLER_ID,DESTINATION_ID,DURATION_SECONDS,RECORD_FILE_NAME,STARTED_AT,FINISHED_AT,ANSWERED_AT)
    VALUES (:vrsId,:asteriskId,:direction,:callerId,:destinationId,:durationSeconds,:recordFileName,:startedAt,:finishedAt,:answeredAt)
    """

private const val SELECT_BY_ASTERISK_ID_QUERY = """
    SELECT TOP 1
        VRS_ID
        ,ASTERISK_ID
        ,DIRECTION
        ,CALLER_ID
        ,DESTINATION_ID
        ,DURATION_SECONDS
        ,RECORD_FILE_NAME
        ,STARTED_AT
        ,FINISHED_AT
        ,ANSWERED_AT
    FROM VRS_CALL_SUMMARY
    WHERE ASTERISK_ID = :asteriskId
    """