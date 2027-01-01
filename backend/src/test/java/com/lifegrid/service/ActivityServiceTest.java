package com.lifegrid.service;

import com.lifegrid.dto.ActivityDto;
import com.lifegrid.dto.BulkDeleteResponseDto;
import com.lifegrid.model.Activity;
import com.lifegrid.model.TaskOccurrence;
import com.lifegrid.model.User;
import com.lifegrid.model.enums.Priority;
import com.lifegrid.model.enums.ScheduleType;
import com.lifegrid.model.enums.TaskStatus;
import com.lifegrid.repository.ActivityRepository;
import com.lifegrid.repository.TaskOccurrenceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class ActivityServiceTest {

    private ActivityService activityService;
    private InMemoryActivityRepository fakeActivityRepo;
    private InMemoryTaskOccurrenceRepository fakeOccurrenceRepo;

    private User user1;
    private User user2;

    @BeforeEach
    void setUp() {
        fakeActivityRepo = new InMemoryActivityRepository();
        fakeOccurrenceRepo = new InMemoryTaskOccurrenceRepository();

        NotificationTemplateEngine templateEngine = new NotificationTemplateEngine();
        activityService = new ActivityService(fakeActivityRepo, fakeOccurrenceRepo, templateEngine);

        user1 = new User();
        user1.setId(1L);
        user1.setUsername("user1");
        user1.setEmail("user1@example.com");

        user2 = new User();
        user2.setId(2L);
        user2.setUsername("user2");
        user2.setEmail("user2@example.com");
    }

    @Test
    void testBulkDelete_SuccessMultiple() {
        Activity act1 = createActivity(101L, user1, "Gym Workout", true);
        Activity act2 = createActivity(102L, user1, "Deep Reading", true);
        Activity act3 = createActivity(103L, user1, "Evening Meditation", true);

        fakeActivityRepo.save(act1);
        fakeActivityRepo.save(act2);
        fakeActivityRepo.save(act3);

        LocalDate today = LocalDate.now();
        // Completed past occurrence (Must be preserved!)
        TaskOccurrence pastCompleted = TaskOccurrence.builder()
                .id(1L).user(user1).activity(act1).occurrenceDate(today.minusDays(1))
                .scheduledStartTime(LocalTime.of(7, 0)).scheduledEndTime(LocalTime.of(8, 0))
                .status(TaskStatus.COMPLETED).build();

        // Future pending occurrence (Must be safely cleaned up!)
        TaskOccurrence futurePending = TaskOccurrence.builder()
                .id(2L).user(user1).activity(act1).occurrenceDate(today.plusDays(2))
                .scheduledStartTime(LocalTime.of(7, 0)).scheduledEndTime(LocalTime.of(8, 0))
                .status(TaskStatus.PENDING).build();

        fakeOccurrenceRepo.save(pastCompleted);
        fakeOccurrenceRepo.save(futurePending);

        BulkDeleteResponseDto response = activityService.deleteActivities(Arrays.asList(101L, 102L), user1);

        assertEquals(2, response.getDeletedCount());
        assertFalse(act1.isActive(), "Schedule 101 should be deactivated");
        assertFalse(act2.isActive(), "Schedule 102 should be deactivated");
        assertTrue(act3.isActive(), "Schedule 103 should remain active");

        // Verify occurrences
        assertTrue(fakeOccurrenceRepo.findById(1L).isPresent(), "Past completed task occurrence must be preserved!");
        assertFalse(fakeOccurrenceRepo.findById(2L).isPresent(), "Future pending occurrence of deleted schedule must be cleaned up!");
    }

    @Test
    void testBulkDelete_UserDataIsolation() {
        Activity user1Act = createActivity(201L, user1, "User 1 Routine", true);
        Activity user2Act = createActivity(202L, user2, "User 2 Secret Routine", true);

        fakeActivityRepo.save(user1Act);
        fakeActivityRepo.save(user2Act);

        // User 1 tries to delete User 2's schedule
        BulkDeleteResponseDto response = activityService.deleteActivities(Arrays.asList(201L, 202L), user1);

        assertEquals(1, response.getDeletedCount(), "Only user1's schedule should be deleted");
        assertFalse(user1Act.isActive(), "User 1 routine should be deactivated");
        assertTrue(user2Act.isActive(), "User 2 routine MUST remain active and untampered!");
    }

    @Test
    void testBulkDelete_EmptyOrNullList() {
        BulkDeleteResponseDto nullResponse = activityService.deleteActivities(null, user1);
        assertEquals(0, nullResponse.getDeletedCount());

        BulkDeleteResponseDto emptyResponse = activityService.deleteActivities(Collections.emptyList(), user1);
        assertEquals(0, emptyResponse.getDeletedCount());
    }

    @Test
    void testAlarmConfigurationPersistenceAndMapping() {
        Activity act = createActivity(301L, user1, "Morning Meditation", true);
        act.setAlarmEnabled(true);
        act.setAlarmMinutesBefore(10);
        act.setAlarmSound("digital_beep");

        ActivityDto dto = activityService.mapToDto(act);

        assertTrue(dto.isAlarmEnabled());
        assertEquals(10, dto.getAlarmMinutesBefore());
        assertEquals("digital_beep", dto.getAlarmSound());
    }

    private Activity createActivity(Long id, User user, String title, boolean active) {
        return Activity.builder()
                .id(id)
                .user(user)
                .title(title)
                .category("Health")
                .priority(Priority.HIGH)
                .scheduleType(ScheduleType.FIXED_WEEKLY)
                .daysOfWeek("MONDAY,TUESDAY,WEDNESDAY,THURSDAY,FRIDAY,SATURDAY,SUNDAY")
                .startTime(LocalTime.of(7, 0))
                .endTime(LocalTime.of(8, 0))
                .emailAlert(true)
                .active(active)
                .build();
    }

    // Lightweight in-memory fakes to execute instantaneously with zero reflection overhead
    static class InMemoryActivityRepository implements ActivityRepository {
        private final Map<Long, Activity> store = new HashMap<>();

        @Override public Optional<Activity> findByIdAndUser(Long id, User user) {
            Activity a = store.get(id);
            if (a != null && a.getUser().getId().equals(user.getId())) return Optional.of(a);
            return Optional.empty();
        }
        @Override public <S extends Activity> S save(S entity) {
            store.put(entity.getId(), entity);
            return entity;
        }
        @Override public List<Activity> findByUserAndActiveTrue(User user) {
            List<Activity> list = new ArrayList<>();
            for (Activity a : store.values()) {
                if (a.getUser().getId().equals(user.getId()) && a.isActive()) list.add(a);
            }
            return list;
        }
        @Override public List<Activity> findByUser(User user) { return new ArrayList<>(store.values()); }
        @Override public List<Activity> findByActiveTrue() { return new ArrayList<>(store.values()); }
        @Override public Optional<Activity> findById(Long aLong) { return Optional.ofNullable(store.get(aLong)); }
        @Override public boolean existsById(Long aLong) { return store.containsKey(aLong); }
        @Override public List<Activity> findAll() { return new ArrayList<>(store.values()); }
        @Override public List<Activity> findAllById(Iterable<Long> longs) { return null; }
        @Override public long count() { return store.size(); }
        @Override public void deleteById(Long aLong) { store.remove(aLong); }
        @Override public void delete(Activity entity) { store.remove(entity.getId()); }
        @Override public void deleteAllById(Iterable<? extends Long> longs) {}
        @Override public void deleteAll(Iterable<? extends Activity> entities) {}
        @Override public void deleteAll() { store.clear(); }
        @Override public void flush() {}
        @Override public <S extends Activity> S saveAndFlush(S entity) { return save(entity); }
        @Override public <S extends Activity> List<S> saveAllAndFlush(Iterable<S> entities) { return null; }
        @Override public void deleteAllInBatch(Iterable<Activity> entities) {}
        @Override public void deleteAllByIdInBatch(Iterable<Long> longs) {}
        @Override public void deleteAllInBatch() {}
        @Override public Activity getOne(Long aLong) { return store.get(aLong); }
        @Override public Activity getById(Long aLong) { return store.get(aLong); }
        @Override public Activity getReferenceById(Long aLong) { return store.get(aLong); }
        @Override public <S extends Activity> Optional<S> findOne(org.springframework.data.domain.Example<S> example) { return Optional.empty(); }
        @Override public <S extends Activity> List<S> findAll(org.springframework.data.domain.Example<S> example) { return null; }
        @Override public <S extends Activity> List<S> findAll(org.springframework.data.domain.Example<S> example, org.springframework.data.domain.Sort sort) { return null; }
        @Override public <S extends Activity> org.springframework.data.domain.Page<S> findAll(org.springframework.data.domain.Example<S> example, org.springframework.data.domain.Pageable pageable) { return null; }
        @Override public <S extends Activity> long count(org.springframework.data.domain.Example<S> example) { return 0; }
        @Override public <S extends Activity> boolean exists(org.springframework.data.domain.Example<S> example) { return false; }
        @Override public <S extends Activity, R> R findBy(org.springframework.data.domain.Example<S> example, java.util.function.Function<org.springframework.data.repository.query.FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
        @Override public <S extends Activity> List<S> saveAll(Iterable<S> entities) { return null; }
        @Override public List<Activity> findAll(org.springframework.data.domain.Sort sort) { return null; }
        @Override public org.springframework.data.domain.Page<Activity> findAll(org.springframework.data.domain.Pageable pageable) { return null; }
    }

    static class InMemoryTaskOccurrenceRepository implements TaskOccurrenceRepository {
        private final Map<Long, TaskOccurrence> store = new HashMap<>();

        @Override public List<TaskOccurrence> findByUserAndActivity(User user, Activity activity) {
            List<TaskOccurrence> list = new ArrayList<>();
            for (TaskOccurrence o : store.values()) {
                if (o.getUser().getId().equals(user.getId()) && o.getActivity().getId().equals(activity.getId())) {
                    list.add(o);
                }
            }
            return list;
        }

        @Override public Optional<TaskOccurrence> findById(Long aLong) { return Optional.ofNullable(store.get(aLong)); }
        @Override public <S extends TaskOccurrence> S save(S entity) {
            store.put(entity.getId(), entity);
            return entity;
        }
        @Override public void delete(TaskOccurrence entity) { store.remove(entity.getId()); }

        @Override public List<TaskOccurrence> findByUserAndOccurrenceDateOrderByScheduledStartTimeAsc(User user, LocalDate date) { return null; }
        @Override public List<TaskOccurrence> findByUserAndOccurrenceDateBetweenOrderByOccurrenceDateAscScheduledStartTimeAsc(User user, LocalDate startDate, LocalDate endDate) { return null; }
        @Override public Optional<TaskOccurrence> findByIdAndUser(Long id, User user) { return Optional.empty(); }
        @Override public boolean existsByUserAndActivityAndOccurrenceDate(User user, Activity activity, LocalDate date) { return false; }
        @Override public List<TaskOccurrence> findPendingTasksForDateOrEarlier(LocalDate date, TaskStatus status) { return null; }
        @Override public List<TaskOccurrence> findPendingTasksNeedingReminder(LocalDate date, TaskStatus status) { return null; }
        @Override public List<TaskOccurrence> findOverdueTasks(LocalDate date, TaskStatus status, LocalTime currentTime) { return null; }
        @Override public List<TaskOccurrence> findMissedTasksPendingEmail(LocalDate minDate, LocalDate maxDate, TaskStatus status) { return List.of(); }
        @Override public long countByUserAndOccurrenceDate(User user, LocalDate date) { return 0; }
        @Override public long countByUserAndOccurrenceDateAndStatus(User user, LocalDate date, TaskStatus status) { return 0; }
        @Override public List<TaskOccurrence> findByUserOrderByOccurrenceDateAsc(User user) { return null; }
        @Override public List<TaskOccurrence> findByUserAndOccurrenceDateLessThanEqualOrderByOccurrenceDateAsc(User user, LocalDate maxDate) { return null; }
        @Override public void flush() {}
        @Override public <S extends TaskOccurrence> S saveAndFlush(S entity) { return null; }
        @Override public <S extends TaskOccurrence> List<S> saveAllAndFlush(Iterable<S> entities) { return null; }
        @Override public void deleteAllInBatch(Iterable<TaskOccurrence> entities) {}
        @Override public void deleteAllByIdInBatch(Iterable<Long> longs) {}
        @Override public void deleteAllInBatch() {}
        @Override public TaskOccurrence getOne(Long aLong) { return null; }
        @Override public TaskOccurrence getById(Long aLong) { return null; }
        @Override public TaskOccurrence getReferenceById(Long aLong) { return null; }
        @Override public <S extends TaskOccurrence> Optional<S> findOne(org.springframework.data.domain.Example<S> example) { return Optional.empty(); }
        @Override public <S extends TaskOccurrence> List<S> findAll(org.springframework.data.domain.Example<S> example) { return null; }
        @Override public <S extends TaskOccurrence> List<S> findAll(org.springframework.data.domain.Example<S> example, org.springframework.data.domain.Sort sort) { return null; }
        @Override public <S extends TaskOccurrence> org.springframework.data.domain.Page<S> findAll(org.springframework.data.domain.Example<S> example, org.springframework.data.domain.Pageable pageable) { return null; }
        @Override public <S extends TaskOccurrence> long count(org.springframework.data.domain.Example<S> example) { return 0; }
        @Override public <S extends TaskOccurrence> boolean exists(org.springframework.data.domain.Example<S> example) { return false; }
        @Override public <S extends TaskOccurrence, R> R findBy(org.springframework.data.domain.Example<S> example, java.util.function.Function<org.springframework.data.repository.query.FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
        @Override public <S extends TaskOccurrence> List<S> saveAll(Iterable<S> entities) { return null; }
        @Override public boolean existsById(Long aLong) { return false; }
        @Override public List<TaskOccurrence> findAll() { return null; }
        @Override public List<TaskOccurrence> findAllById(Iterable<Long> longs) { return null; }
        @Override public long count() { return 0; }
        @Override public void deleteById(Long aLong) {}
        @Override public void deleteAllById(Iterable<? extends Long> longs) {}
        @Override public void deleteAll(Iterable<? extends TaskOccurrence> entities) {}
        @Override public void deleteAll() {}
        @Override public List<TaskOccurrence> findAll(org.springframework.data.domain.Sort sort) { return null; }
        @Override public org.springframework.data.domain.Page<TaskOccurrence> findAll(org.springframework.data.domain.Pageable pageable) { return null; }
    }
}
