package com.lifegrid.service;

import com.lifegrid.dto.MonthlyMoodEnergyDto;
import com.lifegrid.dto.MoodEnergyDto;
import com.lifegrid.dto.MoodEnergyRequest;
import com.lifegrid.model.MoodEnergyLog;
import com.lifegrid.model.User;
import com.lifegrid.repository.MoodEnergyLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class MoodEnergyServiceTest {

    private MoodEnergyService moodEnergyService;
    private InMemoryMoodEnergyLogRepository fakeRepo;
    private User testUser1;
    private User testUser2;
    private LocalDate today;

    @BeforeEach
    void setUp() {
        fakeRepo = new InMemoryMoodEnergyLogRepository();
        moodEnergyService = new MoodEnergyService(fakeRepo);

        testUser1 = new User();
        testUser1.setId(1L);
        testUser1.setUsername("user1");
        testUser1.setEmail("user1@example.com");

        testUser2 = new User();
        testUser2.setId(2L);
        testUser2.setUsername("user2");
        testUser2.setEmail("user2@example.com");

        today = LocalDate.of(2026, 11, 14);
    }

    @Test
    void testSaveNewCheckIn_Success() {
        MoodEnergyRequest req = new MoodEnergyRequest(today, 8, 7, "Feeling productive and focused!");

        MoodEnergyDto dto = moodEnergyService.saveOrUpdateCheckIn(testUser1, req);

        assertNotNull(dto);
        assertEquals(today, dto.getDate());
        assertEquals(8, dto.getMoodScore());
        assertEquals(7, dto.getEnergyScore());
        assertEquals("Feeling productive and focused!", dto.getNotes());
        assertEquals(1, fakeRepo.countByUser(testUser1));
    }

    @Test
    void testUpdateExistingCheckIn_UpsertSemantics_NoDuplicates() {
        // First check-in
        MoodEnergyRequest req1 = new MoodEnergyRequest(today, 6, 5, "Morning reflection");
        moodEnergyService.saveOrUpdateCheckIn(testUser1, req1);
        assertEquals(1, fakeRepo.countByUser(testUser1));

        // Update on same date
        MoodEnergyRequest req2 = new MoodEnergyRequest(today, 9, 8, "Evening update - had a breakthrough!");
        MoodEnergyDto updated = moodEnergyService.saveOrUpdateCheckIn(testUser1, req2);

        // Verify still exactly 1 record, with updated values
        assertEquals(1, fakeRepo.countByUser(testUser1));
        assertEquals(9, updated.getMoodScore());
        assertEquals(8, updated.getEnergyScore());
        assertEquals("Evening update - had a breakthrough!", updated.getNotes());
    }

    @Test
    void testInvalidMoodScore_ThrowsException() {
        MoodEnergyRequest lowReq = new MoodEnergyRequest(today, 0, 7, "Invalid");
        assertThrows(IllegalArgumentException.class, () -> moodEnergyService.saveOrUpdateCheckIn(testUser1, lowReq));

        MoodEnergyRequest highReq = new MoodEnergyRequest(today, 11, 7, "Invalid");
        assertThrows(IllegalArgumentException.class, () -> moodEnergyService.saveOrUpdateCheckIn(testUser1, highReq));
    }

    @Test
    void testInvalidEnergyScore_ThrowsException() {
        MoodEnergyRequest lowReq = new MoodEnergyRequest(today, 5, 0, "Invalid");
        assertThrows(IllegalArgumentException.class, () -> moodEnergyService.saveOrUpdateCheckIn(testUser1, lowReq));

        MoodEnergyRequest highReq = new MoodEnergyRequest(today, 5, 11, "Invalid");
        assertThrows(IllegalArgumentException.class, () -> moodEnergyService.saveOrUpdateCheckIn(testUser1, highReq));
    }

    @Test
    void testUserDataIsolation() {
        // User 1 logs a check-in
        moodEnergyService.saveOrUpdateCheckIn(testUser1, new MoodEnergyRequest(today, 9, 9, "User 1 note"));

        // User 2 queries today
        MoodEnergyDto user2Dto = moodEnergyService.getCheckInForDate(testUser2, today);
        assertNull(user2Dto, "User 2 must not see User 1's check-in");

        // User 1 queries today
        MoodEnergyDto user1Dto = moodEnergyService.getCheckInForDate(testUser1, today);
        assertNotNull(user1Dto);
        assertEquals("User 1 note", user1Dto.getNotes());
    }

    @Test
    void testMonthlyCalculation_AveragesAndDays() {
        List<MoodEnergyLog> logs = List.of(
                createLog(testUser1, LocalDate.of(2026, 11, 1), 8, 7),
                createLog(testUser1, LocalDate.of(2026, 11, 2), 6, 8),
                createLog(testUser1, LocalDate.of(2026, 11, 3), 10, 9)
        );

        MonthlyMoodEnergyDto summary = moodEnergyService.calculateMonthlySummary(2026, 11, logs);

        assertNotNull(summary);
        assertEquals(2026, summary.getYear());
        assertEquals(11, summary.getMonth());
        assertEquals(30, summary.getDaysInMonth());
        assertEquals(3, summary.getTotalCheckIns());
        // Avg mood: (8 + 6 + 10) / 3 = 8.0
        assertEquals(8.0, summary.getAverageMood());
        // Avg energy: (7 + 8 + 9) / 3 = 8.0
        assertEquals(8.0, summary.getAverageEnergy());
        assertEquals(3, summary.getDailyLogs().size());
    }

    @Test
    void testMonthlyCalculation_EmptyMonth() {
        MonthlyMoodEnergyDto summary = moodEnergyService.calculateMonthlySummary(2026, 11, Collections.emptyList());

        assertNotNull(summary);
        assertEquals(0, summary.getTotalCheckIns());
        assertEquals(0.0, summary.getAverageMood());
        assertEquals(0.0, summary.getAverageEnergy());
        assertEquals(30, summary.getDaysInMonth());
        assertTrue(summary.getDailyLogs().isEmpty());
    }

    private MoodEnergyLog createLog(User user, LocalDate date, int mood, int energy) {
        return MoodEnergyLog.builder()
                .user(user)
                .logDate(date)
                .moodScore(mood)
                .energyScore(energy)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    // In-memory fake repository implementation for fast, dependency-free unit testing
    private static class InMemoryMoodEnergyLogRepository implements MoodEnergyLogRepository {
        private final Map<String, MoodEnergyLog> storage = new HashMap<>();
        private long idCounter = 1L;

        private String key(User user, LocalDate date) {
            return user.getId() + "_" + date.toString();
        }

        public int countByUser(User user) {
            return (int) storage.values().stream().filter(l -> l.getUser().getId().equals(user.getId())).count();
        }

        @Override
        public Optional<MoodEnergyLog> findByUserAndLogDate(User user, LocalDate logDate) {
            return Optional.ofNullable(storage.get(key(user, logDate)));
        }

        @Override
        public List<MoodEnergyLog> findByUserAndLogDateBetweenOrderByLogDateAsc(User user, LocalDate startDate, LocalDate endDate) {
            List<MoodEnergyLog> result = new ArrayList<>();
            for (MoodEnergyLog log : storage.values()) {
                if (log.getUser().getId().equals(user.getId()) &&
                        !log.getLogDate().isBefore(startDate) && !log.getLogDate().isAfter(endDate)) {
                    result.add(log);
                }
            }
            result.sort(Comparator.comparing(MoodEnergyLog::getLogDate));
            return result;
        }

        @Override
        public boolean existsByUserAndLogDate(User user, LocalDate logDate) {
            return storage.containsKey(key(user, logDate));
        }

        @Override
        public long countByUserAndLogDateBetween(User user, LocalDate startDate, LocalDate endDate) {
            return findByUserAndLogDateBetweenOrderByLogDateAsc(user, startDate, endDate).size();
        }

        @Override
        public <S extends MoodEnergyLog> S save(S entity) {
            if (entity.getId() == null) {
                entity.setId(idCounter++);
            }
            storage.put(key(entity.getUser(), entity.getLogDate()), entity);
            return entity;
        }

        // Stubbed JpaRepository methods
        @Override public <S extends MoodEnergyLog> List<S> saveAll(Iterable<S> entities) { return null; }
        @Override public Optional<MoodEnergyLog> findById(Long aLong) { return Optional.empty(); }
        @Override public boolean existsById(Long aLong) { return false; }
        @Override public List<MoodEnergyLog> findAll() { return new ArrayList<>(storage.values()); }
        @Override public List<MoodEnergyLog> findAllById(Iterable<Long> longs) { return null; }
        @Override public long count() { return storage.size(); }
        @Override public void deleteById(Long aLong) {}
        @Override public void delete(MoodEnergyLog entity) {}
        @Override public void deleteAllById(Iterable<? extends Long> longs) {}
        @Override public void deleteAll(Iterable<? extends MoodEnergyLog> entities) {}
        @Override public void deleteAll() { storage.clear(); }
        @Override public void flush() {}
        @Override public <S extends MoodEnergyLog> S saveAndFlush(S entity) { return save(entity); }
        @Override public <S extends MoodEnergyLog> List<S> saveAllAndFlush(Iterable<S> entities) { return null; }
        @Override public void deleteAllInBatch(Iterable<MoodEnergyLog> entities) {}
        @Override public void deleteAllByIdInBatch(Iterable<Long> longs) {}
        @Override public void deleteAllInBatch() {}
        @Override public MoodEnergyLog getOne(Long aLong) { return null; }
        @Override public MoodEnergyLog getById(Long aLong) { return null; }
        @Override public MoodEnergyLog getReferenceById(Long aLong) { return null; }
        @Override public <S extends MoodEnergyLog> Optional<S> findOne(org.springframework.data.domain.Example<S> example) { return Optional.empty(); }
        @Override public <S extends MoodEnergyLog> List<S> findAll(org.springframework.data.domain.Example<S> example) { return null; }
        @Override public <S extends MoodEnergyLog> List<S> findAll(org.springframework.data.domain.Example<S> example, org.springframework.data.domain.Sort sort) { return null; }
        @Override public <S extends MoodEnergyLog> org.springframework.data.domain.Page<S> findAll(org.springframework.data.domain.Example<S> example, org.springframework.data.domain.Pageable pageable) { return null; }
        @Override public <S extends MoodEnergyLog> long count(org.springframework.data.domain.Example<S> example) { return 0; }
        @Override public <S extends MoodEnergyLog> boolean exists(org.springframework.data.domain.Example<S> example) { return false; }
        @Override public <S extends MoodEnergyLog, R> R findBy(org.springframework.data.domain.Example<S> example, java.util.function.Function<org.springframework.data.repository.query.FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
        @Override public List<MoodEnergyLog> findAll(org.springframework.data.domain.Sort sort) { return null; }
        @Override public org.springframework.data.domain.Page<MoodEnergyLog> findAll(org.springframework.data.domain.Pageable pageable) { return null; }
    }
}
