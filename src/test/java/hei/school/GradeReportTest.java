package hei.school;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import hei.school.application.TranscriptRepository;
import hei.school.application.TranscriptRow;
import hei.school.application.TranscriptStudent;

class GradeReportTest {

    private final Clock clock = Clock.fixed(
            LocalDateTime.of(2026, 1, 15, 10, 0).atZone(ZoneId.systemDefault()).toInstant(),
            ZoneId.systemDefault());

    private final TranscriptRepository transcripts = mock(TranscriptRepository.class);
    private final GradeReport report = new GradeReport(transcripts, clock);

    private final TranscriptStudent student = new TranscriptStudent(
            1L, "REF-1", "Alice Martin", "alice@test", "2026");

    @Test void unknownStudent_returnsNull() {
        when(transcripts.findStudent(1)).thenReturn(Optional.empty());
        assertNull(report.build(1));
    }

    @Test void noSubmissionAndDeadlinePast_statusNonRendu() {
        when(transcripts.findStudent(1)).thenReturn(Optional.of(student));
        when(transcripts.findRows(1)).thenReturn(List.of(
                new TranscriptRow("TP1", LocalDate.of(2026, 1, 10), null, new BigDecimal("20"),
                        null, null, null, null, null)));

        Map<String, Object> result = report.build(1);
        List<Map<String, Object>> lines = (List<Map<String, Object>>) result.get("exercises");
        assertEquals("NON RENDU", lines.get(0).get("status"));
        assertNull(result.get("average"));
    }

    @Test void noSubmissionAndDeadlineFuture_statusARendre() {
        when(transcripts.findStudent(1)).thenReturn(Optional.of(student));
        when(transcripts.findRows(1)).thenReturn(List.of(
                new TranscriptRow("TP2", LocalDate.of(2026, 1, 20), null, new BigDecimal("20"),
                        null, null, null, null, null)));

        Map<String, Object> result = report.build(1);
        List<Map<String, Object>> lines = (List<Map<String, Object>>) result.get("exercises");
        assertEquals("À RENDRE", lines.get(0).get("status"));
    }

    @Test void submittedButNotGraded_statusEnAttente() {
        when(transcripts.findStudent(1)).thenReturn(Optional.of(student));
        when(transcripts.findRows(1)).thenReturn(List.of(
                new TranscriptRow("TP3", LocalDate.of(2026, 1, 20), null, new BigDecimal("20"),
                        10L, LocalDateTime.of(2026, 1, 14, 9, 0),
                        null, null, null)));

        Map<String, Object> result = report.build(1);
        List<Map<String, Object>> lines = (List<Map<String, Object>>) result.get("exercises");
        assertEquals("EN ATTENTE DE CORRECTION", lines.get(0).get("status"));
    }

    @Test void gradedOnTime_averageComputed() {
        when(transcripts.findStudent(1)).thenReturn(Optional.of(student));
        when(transcripts.findRows(1)).thenReturn(List.of(
                new TranscriptRow("TP1", LocalDate.of(2026, 1, 10), null, new BigDecimal("20"),
                        10L, LocalDateTime.of(2026, 1, 10, 9, 0),
                        new BigDecimal("15"), "bien", null)));

        Map<String, Object> result = report.build(1);
        List<Map<String, Object>> lines = (List<Map<String, Object>>) result.get("exercises");
        assertEquals("CORRIGÉ", lines.get(0).get("status"));
        assertEquals(new BigDecimal("15.0"), lines.get(0).get("grade"));
        assertEquals(new BigDecimal("15.00"), result.get("average"));
    }

    @Test void gradedLate_penaltyApplied() {
        when(transcripts.findStudent(1)).thenReturn(Optional.of(student));
        when(transcripts.findRows(1)).thenReturn(List.of(
                new TranscriptRow("TP1", LocalDate.of(2026, 1, 10), null, new BigDecimal("20"),
                        10L, LocalDateTime.of(2026, 1, 12, 9, 0),
                        new BigDecimal("15"), null, null)));

        Map<String, Object> result = report.build(1);
        List<Map<String, Object>> lines = (List<Map<String, Object>>) result.get("exercises");
        assertEquals(true, lines.get(0).get("late"));
        assertEquals(new BigDecimal("12.0"), lines.get(0).get("grade"));
    }
}