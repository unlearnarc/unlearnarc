package com.unlearnarc.enrollment;

import com.unlearnarc.enrollment.repository.CourseMindMapRepository;
import com.unlearnarc.enrollment.service.CourseMindMapService;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class CourseMindMapTest {
    CourseMindMapRepository repository = mock(CourseMindMapRepository.class);
    CourseMindMapService service = new CourseMindMapService(repository);

    CourseMindMapRepository.Row row(String id, Double best, Double last) {
        var row = mock(CourseMindMapRepository.Row.class);
        when(row.getCourseId()).thenReturn("course");
        when(row.getCourseName()).thenReturn("Course");
        when(row.getTopicId()).thenReturn(id);
        when(row.getTopicName()).thenReturn(id);
        when(row.getBestScore()).thenReturn(best);
        when(row.getLastScore()).thenReturn(last);
        return row;
    }

    @Test void bulkResultPreservesCompletionAndDistinguishesLatestScore() {
        var rows = List.of(row("one", 80.0, 20.0), row("two", 60.0, 60.0), row("three", null, null));
        when(repository.load("learner@example.test", "course")).thenReturn(rows);
        var map = service.generate("learner@example.test", "course");
        assertThat(map.completed()).isFalse();
        assertThat(map.completedTopics()).isEqualTo(1);
        assertThat(map.topics().getFirst().completed()).isTrue();
        assertThat(map.topics().getFirst().lastScore()).isEqualTo(20);
        assertThat(map.topics().get(1).completed()).isFalse();
        assertThat(map.topics().get(2).lastScore()).isNull();
        verify(repository, times(1)).load("learner@example.test", "course");
        verifyNoMoreInteractions(repository);
    }

    @Test void allTopicsAbove60CompleteCourse() {
        var rows = List.of(row("one", 60.001, 60.001));
        when(repository.load("user", "course")).thenReturn(rows);
        assertThat(service.generate("user", "course").completed()).isTrue();
    }

    @Test void emptyCourseDoesNotComplete() {
        var rows = List.of(row(null, null, null));
        when(repository.load("user", "course")).thenReturn(rows);
        var map = service.generate("user", "course");
        assertThat(map.topics()).isEmpty();
        assertThat(map.completed()).isFalse();
    }

    @Test void missingOrUnenrolledCourseIsNotExposed() {
        when(repository.load("other", "course")).thenReturn(List.of());
        assertThatThrownBy(() -> service.generate("other", "course")).isInstanceOf(EntityNotFoundException.class);
    }
}
